/*
 * Piwsic, a fork of Metrolist (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)
@file:Suppress("UNUSED_PARAMETER")

package com.metrolist.shared.ui.memphis

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalToggleButtonDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.material3.IconToggleButtonShapes
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonElevation
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.ToggleButtonSize
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.material3.Button as MaterialButton
import androidx.compose.material3.Card as MaterialCard
import androidx.compose.material3.ExtendedFloatingActionButton as MaterialExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton as MaterialFilledIconButton
import androidx.compose.material3.FilledIconToggleButton as MaterialFilledIconToggleButton
import androidx.compose.material3.FilledTonalButton as MaterialFilledTonalButton
import androidx.compose.material3.FilledTonalIconButton as MaterialFilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton as MaterialFilledTonalIconToggleButton
import androidx.compose.material3.FilledTonalToggleButton as MaterialFilledTonalToggleButton
import androidx.compose.material3.FloatingActionButton as MaterialFloatingActionButton
import androidx.compose.material3.OutlinedButton as MaterialOutlinedButton
import androidx.compose.material3.OutlinedIconButton as MaterialOutlinedIconButton
import androidx.compose.material3.SmallFloatingActionButton as MaterialSmallFloatingActionButton
import androidx.compose.material3.Surface as MaterialSurface
import androidx.compose.material3.TextButton as MaterialTextButton
import androidx.compose.material3.ToggleButton as MaterialToggleButton

// Material components drawn with sharp corners, a black outline and a hard shadow. They keep Material's signatures, so a
// screen adopts them by importing from here. Shapes, borders and elevations passed by callers are accepted and ignored.

private val SharpButtonShapes = ButtonShapes(RectangleShape, RectangleShape)
private val SharpIconButtonShapes = IconButtonShapes(RectangleShape, RectangleShape)
private val SharpIconToggleButtonShapes = IconToggleButtonShapes(RectangleShape, RectangleShape, RectangleShape)
private val SharpToggleButtonShapes = ToggleButtonShapes(RectangleShape, RectangleShape, RectangleShape)

/**
 * Wrappers reserve the minimum touch size outside the outline, because Material would add it inside. [content] receives
 * the caller's value to restore for whatever it holds.
 */
@Composable
private fun MemphisTarget(content: @Composable (minimumSize: Dp) -> Unit) {
    val minimumSize = LocalMinimumInteractiveComponentSize.current
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) { content(minimumSize) }
}

private fun Modifier.touchTarget(minimumSize: Dp): Modifier =
    if (!minimumSize.isSpecified) {
        this
    } else {
        layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            val width = maxOf(placeable.width, minimumSize.roundToPx())
            val height = maxOf(placeable.height, minimumSize.roundToPx())
            layout(width, height) { placeable.placeRelative((width - placeable.width) / 2, (height - placeable.height) / 2) }
        }
    }

/** Backgrounds keep Material's default rectangle and stay plain. A surface that asks for a shape is a card or a control. */
@Composable
private fun Modifier.memphisSurface(
    color: Color,
    shape: Shape,
    outline: Shape,
    enabled: Boolean,
    interactionSource: InteractionSource?,
): Modifier =
    if (shape === RectangleShape || color.alpha < MIN_FILL) {
        this
    } else {
        memphisBox(color, outline, enabled, interactionSource = interactionSource)
    }

@Composable
private fun Modifier.memphisCard(
    colors: CardColors,
    outline: Shape,
    enabled: Boolean,
    interactionSource: InteractionSource?,
): Modifier =
    if (colors.containerColor.alpha < MIN_FILL) {
        this
    } else {
        memphisBox(colors.containerColor, outline, enabled, interactionSource = interactionSource)
    }

private const val MIN_FILL = 0.05f

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.shape,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialButton(
            onClick = onClick,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            shape = RectangleShape,
            colors = colors,
            elevation = null,
            border = null,
            contentPadding = contentPadding,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun Button(
    onClick: () -> Unit,
    shapes: ButtonShapes,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialButton(
            onClick = onClick,
            shapes = SharpButtonShapes,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            colors = colors,
            elevation = null,
            border = null,
            contentPadding = contentPadding,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.filledTonalShape,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    elevation: ButtonElevation? = ButtonDefaults.filledTonalButtonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialFilledTonalButton(
            onClick = onClick,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            shape = RectangleShape,
            colors = colors,
            elevation = null,
            border = null,
            contentPadding = contentPadding,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    shapes: ButtonShapes,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    elevation: ButtonElevation? = ButtonDefaults.filledTonalButtonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialFilledTonalButton(
            onClick = onClick,
            shapes = SharpButtonShapes,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            colors = colors,
            elevation = null,
            border = null,
            contentPadding = contentPadding,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

/** The narrower paddings of the two halves of a split button. */
val SplitLeadingPadding = PaddingValues(horizontal = 16.dp)
val SplitTrailingPadding = PaddingValues(horizontal = 12.dp)

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.outlinedShape,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialOutlinedButton(
            onClick = onClick,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            shape = RectangleShape,
            colors = colors,
            elevation = null,
            border = null,
            contentPadding = contentPadding,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    shapes: ButtonShapes,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
    contentPadding: PaddingValues = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialOutlinedButton(
            onClick = onClick,
            shapes = SharpButtonShapes,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            colors = colors,
            elevation = null,
            border = null,
            contentPadding = contentPadding,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.textShape,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MaterialTextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RectangleShape,
        colors = colors,
        elevation = null,
        border = null,
        contentPadding = contentPadding,
        interactionSource = source,
        content = content,
    )
}

@Composable
fun TextButton(
    onClick: () -> Unit,
    shapes: ButtonShapes,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    elevation: ButtonElevation? = null,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MaterialTextButton(
        onClick = onClick,
        shapes = SharpButtonShapes,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        elevation = null,
        border = null,
        contentPadding = contentPadding,
        interactionSource = source,
        content = content,
    )
}

@Composable
fun FilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = IconButtonDefaults.filledShape,
    colors: IconButtonColors = IconButtonDefaults.filledIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialFilledIconButton(
            onClick = onClick,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            shape = RectangleShape,
            colors = colors,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun FilledIconButton(
    onClick: () -> Unit,
    shapes: IconButtonShapes,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialFilledIconButton(
            onClick = onClick,
            shapes = SharpIconButtonShapes,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            colors = colors,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun FilledTonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = IconButtonDefaults.filledShape,
    colors: IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialFilledTonalIconButton(
            onClick = onClick,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            shape = RectangleShape,
            colors = colors,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun FilledTonalIconButton(
    onClick: () -> Unit,
    shapes: IconButtonShapes,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialFilledTonalIconButton(
            onClick = onClick,
            shapes = SharpIconButtonShapes,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            colors = colors,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun OutlinedIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = IconButtonDefaults.outlinedShape,
    colors: IconButtonColors = IconButtonDefaults.outlinedIconButtonColors(),
    border: BorderStroke? = IconButtonDefaults.outlinedIconButtonBorder(enabled),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialOutlinedIconButton(
            onClick = onClick,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            shape = RectangleShape,
            colors = colors,
            border = null,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun OutlinedIconButton(
    onClick: () -> Unit,
    shapes: IconButtonShapes,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.outlinedIconButtonColors(),
    border: BorderStroke? = IconButtonDefaults.outlinedIconButtonBorder(enabled),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialOutlinedIconButton(
            onClick = onClick,
            shapes = SharpIconButtonShapes,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            colors = colors,
            border = null,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun FilledIconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = IconButtonDefaults.filledShape,
    colors: IconToggleButtonColors = IconButtonDefaults.filledIconToggleButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialFilledIconToggleButton(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = if (checked) colors.checkedContainerColor else colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            shape = RectangleShape,
            colors = colors,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun FilledIconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shapes: IconToggleButtonShapes,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconToggleButtonColors = IconButtonDefaults.filledIconToggleButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialFilledIconToggleButton(
            checked = checked,
            onCheckedChange = onCheckedChange,
            shapes = SharpIconToggleButtonShapes,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = if (checked) colors.checkedContainerColor else colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            colors = colors,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun FilledTonalIconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = IconButtonDefaults.filledShape,
    colors: IconToggleButtonColors = IconButtonDefaults.filledTonalIconToggleButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialFilledTonalIconToggleButton(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = if (checked) colors.checkedContainerColor else colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            shape = RectangleShape,
            colors = colors,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun FilledTonalIconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shapes: IconToggleButtonShapes,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconToggleButtonColors = IconButtonDefaults.filledTonalIconToggleButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialFilledTonalIconToggleButton(
            checked = checked,
            onCheckedChange = onCheckedChange,
            shapes = SharpIconToggleButtonShapes,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = if (checked) colors.checkedContainerColor else colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            enabled = enabled,
            colors = colors,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun ToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: ToggleButtonSize = ToggleButtonDefaults.size,
    enabled: Boolean = true,
    icon: @Composable (() -> Unit)? = null,
    shapes: ToggleButtonShapes = ToggleButtonDefaults.shapesFor(buttonSize),
    colors: ToggleButtonColors = ToggleButtonDefaults.colors(),
    elevation: ToggleButtonElevation? = ToggleButtonDefaults.elevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues =
        ToggleButtonDefaults.contentPaddingFor(buttonSize, hasStartIcon = icon != null),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialToggleButton(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = if (checked) colors.checkedContainerColor else colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            buttonSize = buttonSize,
            enabled = enabled,
            icon = icon,
            shapes = SharpToggleButtonShapes,
            colors = colors,
            elevation = null,
            border = null,
            contentPadding = contentPadding,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun FilledTonalToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: ToggleButtonSize = FilledTonalToggleButtonDefaults.size,
    enabled: Boolean = true,
    icon: @Composable (() -> Unit)? = null,
    shapes: ToggleButtonShapes = FilledTonalToggleButtonDefaults.shapesFor(buttonSize),
    colors: ToggleButtonColors = FilledTonalToggleButtonDefaults.colors(),
    elevation: ToggleButtonElevation? = FilledTonalToggleButtonDefaults.elevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues =
        FilledTonalToggleButtonDefaults.contentPaddingFor(buttonSize, hasStartIcon = icon != null),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialFilledTonalToggleButton(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = if (checked) colors.checkedContainerColor else colors.containerColor,
                        enabled = enabled,
                        interactionSource = source,
                    ),
            buttonSize = buttonSize,
            enabled = enabled,
            icon = icon,
            shapes = SharpToggleButtonShapes,
            colors = colors,
            elevation = null,
            border = null,
            contentPadding = contentPadding,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = FloatingActionButtonDefaults.shape,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    contentColor: Color = contentColorFor(containerColor),
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialFloatingActionButton(
            onClick = onClick,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = containerColor,
                        enabled = true,
                        interactionSource = source,
                    ),
            shape = RectangleShape,
            containerColor = containerColor,
            contentColor = contentColor,
            elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun SmallFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = FloatingActionButtonDefaults.smallShape,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    contentColor: Color = contentColorFor(containerColor),
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialSmallFloatingActionButton(
            onClick = onClick,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = containerColor,
                        enabled = true,
                        interactionSource = source,
                    ),
            shape = RectangleShape,
            containerColor = containerColor,
            contentColor = contentColor,
            elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun ExtendedFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = FloatingActionButtonDefaults.extendedFabShape,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    contentColor: Color = contentColorFor(containerColor),
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialExtendedFloatingActionButton(
            onClick = onClick,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = containerColor,
                        enabled = true,
                        interactionSource = source,
                    ),
            shape = RectangleShape,
            containerColor = containerColor,
            contentColor = contentColor,
            elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun ExtendedFloatingActionButton(
    text: @Composable () -> Unit,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    shape: Shape = FloatingActionButtonDefaults.extendedFabShape,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    contentColor: Color = contentColorFor(containerColor),
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(),
    interactionSource: MutableInteractionSource? = null,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    MemphisTarget { minimumSize ->
        MaterialExtendedFloatingActionButton(
            text = text,
            icon = icon,
            onClick = onClick,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisBox(
                        fill = containerColor,
                        enabled = true,
                        interactionSource = source,
                    ),
            expanded = expanded,
            shape = RectangleShape,
            containerColor = containerColor,
            contentColor = contentColor,
            elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
            interactionSource = source,
        )
    }
}

@Composable
fun Card(
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val outline = shape.sharp()
    MaterialCard(
        modifier = modifier.memphisCard(colors, outline, true, null),
        shape = outline,
        colors = colors,
        elevation = CardDefaults.cardElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        border = null,
        content = content,
    )
}

@Composable
fun Card(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val outline = shape.sharp()
    MemphisTarget { minimumSize ->
        MaterialCard(
            onClick = onClick,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisCard(colors, outline, enabled, source),
            enabled = enabled,
            shape = outline,
            colors = colors,
            elevation = CardDefaults.cardElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
            border = null,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    val outline = shape.sharp()
    MaterialSurface(
        modifier = modifier.memphisSurface(color, shape, outline, true, null),
        shape = outline,
        color = color,
        contentColor = contentColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = null,
        content = content,
    )
}

@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val outline = shape.sharp()
    MemphisTarget { minimumSize ->
        MaterialSurface(
            onClick = onClick,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisSurface(color, shape, outline, enabled, source),
            enabled = enabled,
            shape = outline,
            color = color,
            contentColor = contentColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = null,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun Surface(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val outline = shape.sharp()
    MemphisTarget { minimumSize ->
        MaterialSurface(
            selected = selected,
            onClick = onClick,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisSurface(color, shape, outline, enabled, source),
            enabled = enabled,
            shape = outline,
            color = color,
            contentColor = contentColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = null,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}

@Composable
fun Surface(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val outline = shape.sharp()
    MemphisTarget { minimumSize ->
        MaterialSurface(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier =
                modifier
                    .touchTarget(minimumSize)
                    .memphisSurface(color, shape, outline, enabled, source),
            enabled = enabled,
            shape = outline,
            color = color,
            contentColor = contentColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = null,
            interactionSource = source,
        ) { CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumSize) { content() } }
    }
}
