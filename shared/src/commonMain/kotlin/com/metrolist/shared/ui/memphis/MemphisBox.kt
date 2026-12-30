/*
 * Piwsic, a fork of Metrolist (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.memphis

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp

/**
 * The look every raised element shares: a black outline and a hard shadow in another bright color.
 *
 * The shadow is drawn outside the element's bounds, like a Material elevation, so it needs no layout space. While
 * [interactionSource] is pressed the element slides onto its shadow.
 */
@Composable
fun Modifier.memphisBox(
    fill: Color,
    shape: Shape = RectangleShape,
    enabled: Boolean = true,
    raised: Boolean = true,
    interactionSource: InteractionSource? = null,
    shadow: Color = memphisShadowColor(fill),
    ink: Color = MaterialTheme.colorScheme.ink,
): Modifier {
    val pressed = interactionSource?.let { pressProgress(it) }
    return drawWithContent {
        val small = size.minDimension < SmallSize.toPx()
        val offset = if (raised && enabled) (Memphis.ShadowOffset * if (small) 0.5f else 1f).toPx() else 0f
        val stroke = (Memphis.Outline * if (small) 0.6f else 1f).toPx()
        drawMemphisBox(
            outline = shape.createOutline(size, layoutDirection, this),
            offset = offset,
            press = pressed?.value ?: 0f,
            stroke = stroke,
            shadow = shadow,
            ink = if (enabled) ink else ink.copy(alpha = DISABLED_INK),
        )
    }
}

/** Artwork: clipped to [shape] and outlined, with a hard shadow unless it is part of a row. */
@Composable
fun Modifier.memphisClip(
    shape: Shape,
    raised: Boolean = true,
): Modifier = memphisBox(MaterialTheme.colorScheme.surface, shape, raised = raised).clip(shape)

/** The space between the rows of a [memphisGroup], where its ink shows as a rule. */
val MemphisGroupGap = 2.dp

/** A column whose rows share one outline and shadow. The rows need their own fill and [MemphisGroupGap] between them. */
@Composable
fun Modifier.memphisGroup(): Modifier = memphisBox(MaterialTheme.colorScheme.surfaceContainer).background(MaterialTheme.colorScheme.ink)

@Composable
private fun pressProgress(interactionSource: InteractionSource): State<Float> {
    val isPressed by interactionSource.collectIsPressedAsState()
    return animateFloatAsState(if (isPressed) 1f else 0f, tween(if (isPressed) PRESS_MILLIS else RELEASE_MILLIS))
}

private fun ContentDrawScope.drawMemphisBox(
    outline: Outline,
    offset: Float,
    press: Float,
    stroke: Float,
    shadow: Color,
    ink: Color,
) {
    val slide = offset * press
    if (offset > slide) drawHardShadow(outline, offset, slide, shadow)
    translate(slide, slide) {
        this@drawMemphisBox.drawContent()
        // Half of the line would fall outside; keep all of it on the element so it meets the shadow cleanly.
        if (outline is Outline.Rectangle) {
            drawRect(ink, Offset(stroke / 2, stroke / 2), Size(size.width - stroke, size.height - stroke), style = Stroke(stroke))
        } else {
            drawOutline(outline, ink, style = Stroke(stroke))
        }
    }
}

/** Only the part the element leaves uncovered, so a translucent element does not show its own shadow through. */
private fun DrawScope.drawHardShadow(
    outline: Outline,
    offset: Float,
    slide: Float,
    color: Color,
) {
    if (outline is Outline.Rectangle) {
        val width = size.width
        val height = size.height
        drawRect(color, Offset(width + slide, offset), Size(offset - slide, height))
        drawRect(color, Offset(offset, height + slide), Size(width - offset + slide, offset - slide))
        return
    }
    val body = Path().apply { addOutline(outline) }
    if (slide > 0f) body.translate(Offset(slide, slide))
    clipPath(body, ClipOp.Difference) { translate(offset, offset) { drawOutline(outline, color) } }
}

private val SmallSize = 30.dp
private const val DISABLED_INK = 0.38f
private const val PRESS_MILLIS = 60
private const val RELEASE_MILLIS = 140
