/*
 * Piwsic, a fork of Metrolist (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.memphis

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class Doodle { TRIANGLE, CIRCLE, ZIGZAG, DOTS, RING, SQUARE }

/** A shape on the backdrop. [x] and [y] are its center in a tile, [size] its width, all in dp. */
private class Placed(
    val doodle: Doodle,
    val x: Float,
    val y: Float,
    val size: Float,
    val degrees: Float,
    val accent: Int,
)

private const val TILE_WIDTH = 380f
private const val TILE_HEIGHT = 430f

// Kept near the edges of a phone-wide tile and small, so most of the text above lies on plain paper.
private val Tile =
    listOf(
        Placed(Doodle.TRIANGLE, 44f, 62f, 34f, 18f, 0),
        Placed(Doodle.DOTS, 318f, 58f, 52f, 0f, 3),
        Placed(Doodle.ZIGZAG, 186f, 118f, 62f, -12f, 1),
        Placed(Doodle.CIRCLE, 346f, 164f, 26f, 0f, 2),
        Placed(Doodle.SQUARE, 26f, 208f, 24f, 24f, 1),
        Placed(Doodle.RING, 232f, 232f, 30f, 0f, 0),
        Placed(Doodle.DOTS, 74f, 296f, 52f, 0f, 1),
        Placed(Doodle.TRIANGLE, 330f, 300f, 30f, -24f, 3),
        Placed(Doodle.ZIGZAG, 292f, 392f, 58f, 16f, 0),
        Placed(Doodle.CIRCLE, 150f, 372f, 20f, 0f, 3),
        Placed(Doodle.TRIANGLE, 28f, 396f, 28f, 160f, 2),
    )

/** Paper with scattered triangles, circles, zigzags and dot grids. The shapes are pale so text on top stays readable. */
@Composable
fun Modifier.memphisBackdrop(color: Color = MaterialTheme.colorScheme.surface): Modifier {
    // Pure black is chosen to save power on OLED screens, so it stays empty.
    if (color == Color.Black || color.alpha < 1f) return background(color)
    val accents = LocalMemphisAccents.current.colors
    val strength =
        when {
            Settings.shared.usesHighContrast -> 0.18f
            color.luminance() > 0.5f -> 0.45f
            else -> 0.34f
        }
    return drawWithCache { backdrop(color, accents.map { lerp(color, it, strength) }) }
}

private fun CacheDrawScope.backdrop(
    paper: Color,
    accents: List<Color>,
): DrawResult {
    val tile = Size(TILE_WIDTH.dp.toPx(), TILE_HEIGHT.dp.toPx())
    val fills = accents.map { Path() }
    val lines = accents.map { Path() }
    val columns = (size.width / tile.width).toInt() + 1
    val rows = (size.height / tile.height).toInt() + 1
    for (row in 0 until rows) {
        for (column in 0 until columns) {
            val corner = Offset(column * tile.width, row * tile.height)
            Tile.forEach { placed ->
                // Each tile shifts the colors, so the repeat does not show.
                val accent = (placed.accent + row + column * 2) % accents.size
                val center = corner + Offset(placed.x.dp.toPx(), placed.y.dp.toPx())
                val path = if (placed.doodle == Doodle.ZIGZAG || placed.doodle == Doodle.RING) lines[accent] else fills[accent]
                path.addDoodle(placed.doodle, center, placed.size.dp.toPx(), placed.degrees)
            }
        }
    }
    val line = Stroke(4.dp.toPx(), cap = StrokeCap.Square, join = StrokeJoin.Miter)
    return onDrawBehind {
        drawRect(paper)
        accents.forEachIndexed { index, accent ->
            drawPath(fills[index], accent, style = Fill)
            drawPath(lines[index], accent, style = line)
        }
    }
}

private fun Path.addDoodle(
    doodle: Doodle,
    center: Offset,
    size: Float,
    degrees: Float,
) {
    fun polygon(
        corners: Int,
        startDegrees: Float,
    ) {
        repeat(corners) { index ->
            val point = center + polar(startDegrees + degrees + index * 360f / corners, size / 2)
            if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
        }
        close()
    }
    when (doodle) {
        Doodle.TRIANGLE -> {
            polygon(3, -90f)
        }

        Doodle.SQUARE -> {
            polygon(4, 45f)
        }

        Doodle.CIRCLE, Doodle.RING -> {
            addOval(Rect(center, size / 2))
        }

        Doodle.ZIGZAG -> {
            val along = polar(degrees, size / ZIGZAG_LEGS)
            val across = polar(degrees + 90f, size / ZIGZAG_LEGS / 2)
            repeat(ZIGZAG_LEGS + 1) { index ->
                val point = center + along * (index - ZIGZAG_LEGS / 2f) + across * (if (index % 2 == 0) 1f else -1f)
                if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
            }
        }

        Doodle.DOTS -> {
            val gap = size / (DOT_GRID - 1)
            repeat(DOT_GRID * DOT_GRID) { index ->
                val offset = Offset((index % DOT_GRID) * gap, (index / DOT_GRID) * gap) - Offset(size / 2, size / 2)
                addOval(Rect(center + offset, gap / 5))
            }
        }
    }
}

private fun polar(
    degrees: Float,
    length: Float,
): Offset {
    val radians = degrees * PI.toFloat() / 180f
    return Offset(cos(radians) * length, sin(radians) * length)
}

/** A flat color under a grid of dots, offset on every other row like halftone print. */
fun Modifier.memphisDots(
    color: Color,
    dots: Color,
): Modifier =
    drawWithCache {
        val gap = 12.dp.toPx()
        val area = size
        val points =
            buildList {
                var row = 0
                while (row * gap / 2 < area.height + gap) {
                    var x = if (row % 2 == 0) gap / 4 else gap * 3 / 4
                    while (x < area.width + gap) {
                        add(Offset(x, row * gap / 2 + gap / 4))
                        x += gap
                    }
                    row++
                }
            }
        val dot = 2.4.dp.toPx()
        onDrawBehind {
            clipRect {
                drawRect(color)
                drawPoints(points, PointMode.Points, dots, strokeWidth = dot, cap = StrokeCap.Round)
            }
        }
    }

private const val ZIGZAG_LEGS = 5
private const val DOT_GRID = 4
