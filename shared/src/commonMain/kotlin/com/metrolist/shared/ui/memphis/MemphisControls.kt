/**
 * Piwsic, a fork of Metrolist
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.memphis

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FabPosition
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuGroupShapes
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.material3.DropdownMenuGroup as MaterialDropdownMenuGroup
import androidx.compose.material3.LargeFlexibleTopAppBar as MaterialLargeFlexibleTopAppBar
import androidx.compose.material3.LargeTopAppBar as MaterialLargeTopAppBar
import androidx.compose.material3.Scaffold as MaterialScaffold
import androidx.compose.material3.Slider as MaterialSlider
import androidx.compose.material3.TopAppBar as MaterialTopAppBar

/** Material's scaffold on patterned paper. */
@Composable
fun Scaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = MaterialTheme.colorScheme.background,
    contentColor: Color = contentColorFor(containerColor),
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
    content: @Composable (PaddingValues) -> Unit,
) {
    val patterned = containerColor.alpha == 1f && containerColor != Color.Black
    MaterialScaffold(
        modifier = if (patterned) modifier.memphisBackdrop(containerColor) else modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = snackbarHost,
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = floatingActionButtonPosition,
        containerColor = if (patterned) Color.Transparent else containerColor,
        contentColor = contentColor,
        contentWindowInsets = contentWindowInsets,
        content = content,
    )
}

/** The black rule under an opaque bar. Bars that float over artwork are transparent and go without it. */
@Composable
private fun Modifier.barRule(colors: TopAppBarColors): Modifier =
    if (colors.containerColor.alpha < 1f) this else memphisRule(Alignment.Bottom)

/** A black rule along the top or bottom edge. */
@Composable
fun Modifier.memphisRule(edge: Alignment.Vertical): Modifier {
    val ink = MaterialTheme.colorScheme.ink
    return drawWithContent {
        drawContent()
        val line = Memphis.Outline.toPx()
        val y = if (edge == Alignment.Top) line / 2 else size.height - line / 2
        if (size.height > line) drawLine(ink, Offset(0f, y), Offset(size.width, y), line)
    }
}

@Composable
fun TopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    expandedHeight: Dp = TopAppBarDefaults.TopAppBarExpandedHeight,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(),
    scrollBehavior: TopAppBarScrollBehavior? = null,
) = MaterialTopAppBar(
    title = title,
    modifier = modifier.barRule(colors),
    navigationIcon = navigationIcon,
    actions = actions,
    expandedHeight = expandedHeight,
    windowInsets = windowInsets,
    colors = colors,
    scrollBehavior = scrollBehavior,
)

@Composable
fun TopAppBar(
    title: @Composable () -> Unit,
    subtitle: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    titleHorizontalAlignment: Alignment.Horizontal = Alignment.Start,
    expandedHeight: Dp = TopAppBarDefaults.TopAppBarExpandedHeight,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(),
    scrollBehavior: TopAppBarScrollBehavior? = null,
) = MaterialTopAppBar(
    title = title,
    subtitle = subtitle,
    modifier = modifier.barRule(colors),
    navigationIcon = navigationIcon,
    actions = actions,
    titleHorizontalAlignment = titleHorizontalAlignment,
    expandedHeight = expandedHeight,
    windowInsets = windowInsets,
    colors = colors,
    scrollBehavior = scrollBehavior,
)

@Composable
fun LargeTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    collapsedHeight: Dp = TopAppBarDefaults.LargeAppBarCollapsedHeight,
    expandedHeight: Dp = TopAppBarDefaults.LargeAppBarExpandedHeight,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(),
    scrollBehavior: TopAppBarScrollBehavior? = null,
) = MaterialLargeTopAppBar(
    title = title,
    modifier = modifier.barRule(colors),
    navigationIcon = navigationIcon,
    actions = actions,
    collapsedHeight = collapsedHeight,
    expandedHeight = expandedHeight,
    windowInsets = windowInsets,
    colors = colors,
    scrollBehavior = scrollBehavior,
)

@Composable
fun LargeFlexibleTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: (@Composable () -> Unit)? = null,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    titleHorizontalAlignment: Alignment.Horizontal = Alignment.Start,
    collapsedHeight: Dp = TopAppBarDefaults.LargeAppBarCollapsedHeight,
    expandedHeight: Dp =
        if (subtitle != null) {
            TopAppBarDefaults.LargeFlexibleAppBarWithSubtitleExpandedHeight
        } else {
            TopAppBarDefaults.LargeFlexibleAppBarWithoutSubtitleExpandedHeight
        },
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(),
    scrollBehavior: TopAppBarScrollBehavior? = null,
) = MaterialLargeFlexibleTopAppBar(
    title = title,
    modifier = modifier.barRule(colors),
    subtitle = subtitle,
    navigationIcon = navigationIcon,
    actions = actions,
    titleHorizontalAlignment = titleHorizontalAlignment,
    collapsedHeight = collapsedHeight,
    expandedHeight = expandedHeight,
    windowInsets = windowInsets,
    colors = colors,
    scrollBehavior = scrollBehavior,
)

/** Popups clip whatever leaves their window, so menus are outlined but have no hard shadow. */
@Composable
fun memphisBorder(): BorderStroke = BorderStroke(Memphis.Outline, MaterialTheme.colorScheme.ink)

@Composable
fun DropdownMenuGroup(
    shapes: MenuGroupShapes,
    modifier: Modifier = Modifier,
    containerColor: Color = MenuDefaults.groupStandardContainerColor,
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = memphisBorder(),
    contentPadding: PaddingValues = MenuDefaults.DropdownMenuGroupContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) = MaterialDropdownMenuGroup(
    shapes = remember { MenuGroupShapes(RectangleShape, RectangleShape) },
    modifier = modifier,
    containerColor = containerColor,
    tonalElevation = tonalElevation,
    shadowElevation = shadowElevation,
    border = border,
    contentPadding = contentPadding,
    interactionSource = interactionSource,
    content = content,
)

/** Material fixes its switch to a pill, so this one is drawn from scratch: a square thumb in a square, outlined track. */
@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    thumbContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val scheme = MaterialTheme.colorScheme
    val track by animateColorAsState(if (checked) scheme.primaryContainer else scheme.surfaceContainerHighest)
    val thumb = if (checked) scheme.secondaryContainer else scheme.surfaceContainerLowest
    val position by animateFloatAsState(if (checked) 1f else 0f)
    Box(
        modifier =
            modifier
                .then(
                    if (onCheckedChange == null) {
                        Modifier
                    } else {
                        Modifier.minimumInteractiveComponentSize().toggleable(
                            value = checked,
                            enabled = enabled,
                            role = Role.Switch,
                            interactionSource = source,
                            indication = null,
                            onValueChange = onCheckedChange,
                        )
                    },
                ).alpha(if (enabled) 1f else DISABLED_ALPHA)
                .size(SwitchWidth, SwitchHeight)
                .memphisBox(fill = track, raised = enabled, interactionSource = source)
                .background(track),
        contentAlignment = Alignment.CenterStart,
    ) {
        val ink = scheme.ink
        Box(
            modifier =
                Modifier
                    .offset { IntOffset(((SwitchWidth - SwitchHeight) * position).roundToPx(), 0) }
                    .size(SwitchHeight)
                    .drawWithContent {
                        val line = Memphis.Outline.toPx()
                        drawRect(thumb)
                        drawRect(ink, Offset(line / 2, line / 2), Size(size.width - line, size.height - line), style = Stroke(line))
                        drawContent()
                    },
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides if (checked) scheme.onSecondaryContainer else scheme.onSurfaceVariant) {
                thumbContent?.invoke()
            }
        }
    }
}

private val SwitchWidth = 50.dp
private val SwitchHeight = 28.dp
private const val DISABLED_ALPHA = 0.45f

@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors = SliderDefaults.colors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val state = remember(steps, valueRange) { SliderState(value, steps, valueRange) }
    state.value = value
    Slider(
        state = state,
        modifier = modifier,
        enabled = enabled,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        colors = colors,
        interactionSource = interactionSource,
    )
}

@Composable
fun Slider(
    state: SliderState,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors = SliderDefaults.colors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    thumb: @Composable (SliderState) -> Unit = { MemphisThumb(interactionSource, colors, enabled) },
    track: @Composable (SliderState) -> Unit = { MemphisTrack(it, colors, enabled) },
) = MaterialSlider(
    state = state,
    modifier = modifier,
    enabled = enabled,
    onValueChange = onValueChange,
    onValueChangeFinished = onValueChangeFinished,
    colors = colors,
    interactionSource = interactionSource,
    thumb = thumb,
    track = track,
)

@Composable
private fun MemphisThumb(
    interactionSource: MutableInteractionSource,
    colors: SliderColors,
    enabled: Boolean,
) {
    val fill = MaterialTheme.colorScheme.secondaryContainer
    Box(
        Modifier
            .size(18.dp, 28.dp)
            .memphisBox(fill = fill, enabled = enabled, interactionSource = interactionSource)
            .background(if (enabled) fill else colors.disabledThumbColor),
    )
}

@Composable
private fun MemphisTrack(
    state: SliderState,
    colors: SliderColors,
    enabled: Boolean,
) {
    val active = if (enabled) colors.activeTrackColor else colors.disabledActiveTrackColor
    val inactive = if (enabled) colors.inactiveTrackColor else colors.disabledInactiveTrackColor
    val ink = MaterialTheme.colorScheme.ink.copy(alpha = if (enabled) 1f else DISABLED_ALPHA)
    Box(
        Modifier.fillMaxWidth().height(12.dp).drawWithContent {
            val range = state.trackRange.endInclusive - state.trackRange.start
            val fraction = if (range == 0f) 0f else ((state.value - state.trackRange.start) / range).coerceIn(0f, 1f)
            val rtl = layoutDirection == LayoutDirection.Rtl
            val filled = size.width * fraction
            val line = Memphis.Outline.toPx() * 0.8f
            drawRect(inactive)
            drawRect(active, Offset(if (rtl) size.width - filled else 0f, 0f), Size(filled, size.height))
            for (step in 1..state.steps) {
                val x = size.width * step / (state.steps + 1)
                drawLine(ink, Offset(x, 0f), Offset(x, size.height), line / 2)
            }
            drawRect(ink, Offset(line / 2, line / 2), Size(size.width - line, size.height - line), style = Stroke(line))
        },
    )
}

/** A bottom bar with square, outlined indicators; Material's are always pills. Labels show unless [label] is null. */
@Composable
fun MemphisNavigationBar(
    containerColor: Color,
    windowInsets: WindowInsets,
    height: Dp,
    spread: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Box(modifier.fillMaxWidth().background(containerColor).memphisRule(Alignment.Top)) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(windowInsets)
                    .height(height)
                    .padding(top = Memphis.Outline)
                    .selectableGroup(),
            horizontalArrangement = if (spread) Arrangement.Start else Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
fun RowScope.MemphisNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    label: (@Composable () -> Unit)?,
    spread: Boolean,
    modifier: Modifier = Modifier,
) {
    val source = remember { MutableInteractionSource() }
    val scheme = MaterialTheme.colorScheme
    val color = if (selected) scheme.onSecondaryContainer else scheme.onSurfaceVariant
    Column(
        modifier =
            modifier
                .then(if (spread) Modifier.weight(1f) else Modifier.widthIn(min = 96.dp))
                .fillMaxHeight()
                .selectable(selected, source, indication = ripple(), role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
    ) {
        Box(
            modifier =
                Modifier
                    .size(56.dp, 32.dp)
                    .then(
                        if (selected) {
                            Modifier.memphisBox(scheme.secondaryContainer, interactionSource = source).background(scheme.secondaryContainer)
                        } else {
                            Modifier
                        },
                    ),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides color, content = icon)
        }
        if (label != null) {
            CompositionLocalProvider(LocalContentColor provides if (selected) scheme.onSurface else scheme.onSurfaceVariant) {
                ProvideTextStyle(MaterialTheme.typography.labelLarge.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize), label)
            }
        }
    }
}
