/*
 * Piwsic, a fork of Metrolist (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.memphis

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.logo_foreground
import org.jetbrains.compose.resources.painterResource

/** The logo on a dotted card among loose shapes, in the upper half of the welcome page. [progress] sways them. */
@Composable
fun WelcomeArt(
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val logo = painterResource(Res.drawable.logo_foreground)
    val accents = LocalMemphisAccents.current.colors
    val ink = MaterialTheme.colorScheme.ink
    Canvas(modifier) {
        val sway = progress() * 2f - 1f
        val landscape = size.width > size.height
        val side = if (landscape) size.height * 0.34f else minOf(size.width * 0.46f, size.height * 0.25f)
        val middle = if (landscape) Offset(size.width * 0.82f, size.height * 0.4f) else Offset(size.width / 2, size.height * 0.31f)

        piece(
            middle + Offset(-0.86f, 0.34f + sway * 0.05f) * side,
            side * 0.5f,
            -18f + sway * 14f,
            accents[2],
            accents[3],
            ink,
        ) { triangle(it) }
        piece(middle + Offset(0.84f, -0.4f - sway * 0.06f) * side, side * 0.4f, 0f, accents[0], accents[2], ink) { circle(it) }
        zigzag(middle + Offset(0.86f, 0.46f + sway * 0.04f) * side, side * 0.62f, -14f - sway * 8f, accents[3], ink)
        dotGrid(middle + Offset(-0.82f, -0.44f) * side, side * 0.36f, ink)
        piece(middle, side, -5f + sway * 3f, accents[1], accents[0], ink) { square(it) }
        rotate(-5f + sway * 3f, middle) {
            val glyph = side * 1.02f
            translate(middle.x - glyph / 2, middle.y - glyph / 2) { with(logo) { draw(Size(glyph, glyph)) } }
        }
    }
}

private fun DrawScope.piece(
    center: Offset,
    side: Float,
    degrees: Float,
    fill: Color,
    shadow: Color,
    ink: Color,
    build: Path.(Float) -> Unit,
) {
    val path = Path().apply { build(side) }
    val offset = Memphis.ShadowOffset.toPx() * 2
    // The shadow falls the same way however the piece is turned, as if one light lit them all.
    listOf(offset to shadow, 0f to fill).forEach { (shift, color) ->
        translate(center.x + shift, center.y + shift) { rotate(degrees, Offset.Zero) { drawPath(path, color) } }
    }
    translate(center.x, center.y) {
        rotate(degrees, Offset.Zero) { drawPath(path, ink, style = Stroke(Memphis.Outline.toPx(), join = StrokeJoin.Miter)) }
    }
}

private fun Path.square(side: Float) {
    moveTo(-side / 2, -side / 2)
    lineTo(side / 2, -side / 2)
    lineTo(side / 2, side / 2)
    lineTo(-side / 2, side / 2)
    close()
}

private fun Path.triangle(side: Float) {
    moveTo(0f, -side / 2)
    lineTo(side / 2, side / 2)
    lineTo(-side / 2, side / 2)
    close()
}

private fun Path.circle(side: Float) {
    addOval(Rect(Offset.Zero, side / 2))
}

private fun DrawScope.zigzag(
    center: Offset,
    width: Float,
    degrees: Float,
    color: Color,
    ink: Color,
) {
    val step = width / ZIGZAG_STEPS
    val path =
        Path().apply {
            repeat(ZIGZAG_STEPS + 1) { index ->
                val x = index * step - width / 2
                val y = if (index % 2 == 0) step / 2 else -step / 2
                if (index == 0) moveTo(x, y) else lineTo(x, y)
            }
        }
    val line = 8.dp.toPx()
    translate(center.x, center.y) {
        rotate(degrees, Offset.Zero) {
            drawPath(path, ink, style = Stroke(line + Memphis.Outline.toPx() * 2, join = StrokeJoin.Miter))
            drawPath(path, color, style = Stroke(line, join = StrokeJoin.Miter))
        }
    }
}

private fun DrawScope.dotGrid(
    center: Offset,
    side: Float,
    color: Color,
) {
    val gap = side / (DOTS_PER_SIDE - 1)
    repeat(DOTS_PER_SIDE * DOTS_PER_SIDE) { index ->
        val dot = Offset((index % DOTS_PER_SIDE) * gap, (index / DOTS_PER_SIDE) * gap)
        drawCircle(color, gap / 6, center - Offset(side / 2, side / 2) + dot)
    }
}

private const val ZIGZAG_STEPS = 6
private const val DOTS_PER_SIDE = 5
