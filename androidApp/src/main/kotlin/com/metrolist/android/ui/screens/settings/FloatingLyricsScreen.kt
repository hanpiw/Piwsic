@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.screens.settings

import android.app.StatusBarManager
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.metrolist.android.R
import com.metrolist.android.floatinglyrics.FloatingLyricsFrame
import com.metrolist.android.floatinglyrics.FloatingLyricsStyle
import com.metrolist.android.floatinglyrics.FloatingLyricsView
import com.metrolist.android.floatinglyrics.floatingLyricsTile
import com.metrolist.android.floatinglyrics.maxFloatingLyricsOpacity
import com.metrolist.android.floatinglyrics.overlayPermissionIntent
import com.metrolist.android.utils.startActivitySafely
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.floating_lyrics
import com.metrolist.shared.generated.resources.floating_lyrics_add_tile
import com.metrolist.shared.generated.resources.floating_lyrics_add_tile_desc
import com.metrolist.shared.generated.resources.floating_lyrics_background
import com.metrolist.shared.generated.resources.floating_lyrics_background_desc
import com.metrolist.shared.generated.resources.floating_lyrics_enable_desc
import com.metrolist.shared.generated.resources.floating_lyrics_hide_when_paused
import com.metrolist.shared.generated.resources.floating_lyrics_offset
import com.metrolist.shared.generated.resources.floating_lyrics_opacity
import com.metrolist.shared.generated.resources.floating_lyrics_opacity_limit
import com.metrolist.shared.generated.resources.floating_lyrics_permission
import com.metrolist.shared.generated.resources.floating_lyrics_permission_desc
import com.metrolist.shared.generated.resources.floating_lyrics_position
import com.metrolist.shared.generated.resources.floating_lyrics_position_bottom
import com.metrolist.shared.generated.resources.floating_lyrics_position_center
import com.metrolist.shared.generated.resources.floating_lyrics_position_top
import com.metrolist.shared.generated.resources.floating_lyrics_preview_line
import com.metrolist.shared.generated.resources.floating_lyrics_preview_next
import com.metrolist.shared.generated.resources.floating_lyrics_preview_translation
import com.metrolist.shared.generated.resources.floating_lyrics_restricted
import com.metrolist.shared.generated.resources.floating_lyrics_restricted_desc
import com.metrolist.shared.generated.resources.floating_lyrics_second_line
import com.metrolist.shared.generated.resources.floating_lyrics_second_line_next
import com.metrolist.shared.generated.resources.floating_lyrics_second_line_translation
import com.metrolist.shared.generated.resources.lyrics_text_size
import com.metrolist.shared.generated.resources.none
import com.metrolist.shared.generated.resources.percent_symbol
import com.metrolist.shared.settings.FloatingLyricsAnchor
import com.metrolist.shared.settings.FloatingLyricsOffsetRange
import com.metrolist.shared.settings.FloatingLyricsSecondLine
import com.metrolist.shared.settings.FloatingLyricsTextSizeRange
import com.metrolist.shared.settings.MIN_FLOATING_LYRICS_OPACITY
import com.metrolist.shared.ui.utils.segmentedGroupShape
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import com.metrolist.shared.settings.Settings as SharedSettings

@Composable
fun FloatingLyricsScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val settings = SharedSettings.shared
    val maxOpacity = remember(context) { maxFloatingLyricsOpacity(context) }
    val style = FloatingLyricsStyle.fromSettings(maxOpacity)
    var hasPermission by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    LifecycleResumeEffect(context) {
        hasPermission = Settings.canDrawOverlays(context)
        onPauseOrDispose {}
    }

    SettingsSubScreen(
        title = stringResource(Res.string.floating_lyrics),
        onNavigateBack = onNavigateBack,
    ) {
        FloatingLyricsPreview(style)
        SettingsSubScreenGroup(
            items =
                buildList {
                    add(
                        switchSettingsItem(
                            title = stringResource(Res.string.floating_lyrics),
                            description = stringResource(Res.string.floating_lyrics_enable_desc),
                            checked = settings.floatingLyricsEnabled,
                            onCheckedChange = { enabled ->
                                settings.floatingLyricsEnabled = enabled
                                if (enabled && !hasPermission) context.startActivitySafely(overlayPermissionIntent(context))
                            },
                        ),
                    )
                    if (!hasPermission) {
                        add(
                            SettingsSubScreenItem(
                                title = stringResource(Res.string.floating_lyrics_permission),
                                description = stringResource(Res.string.floating_lyrics_permission_desc),
                                onClick = { context.startActivitySafely(overlayPermissionIntent(context)) },
                            ),
                        )
                        // Android 15 locks this permission for apps installed from an APK file until the user lifts it.
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                            add(
                                SettingsSubScreenItem(
                                    title = stringResource(Res.string.floating_lyrics_restricted),
                                    description = stringResource(Res.string.floating_lyrics_restricted_desc),
                                    onClick = { context.startActivitySafely(appInfoIntent(context)) },
                                ),
                            )
                        }
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        add(
                            SettingsSubScreenItem(
                                title = stringResource(Res.string.floating_lyrics_add_tile),
                                description = stringResource(Res.string.floating_lyrics_add_tile_desc),
                                onClick = {
                                    context
                                        .getSystemService(StatusBarManager::class.java)
                                        ?.requestAddTileService(
                                            floatingLyricsTile(context),
                                            context.getString(R.string.floating_lyrics),
                                            Icon.createWithResource(context, R.drawable.ic_floating_lyrics),
                                            context.mainExecutor,
                                        ) {}
                                },
                            ),
                        )
                    }
                },
        )
        SettingsSubScreenGroup(
            items =
                listOf(
                    listChooserSettingsItem(
                        title = stringResource(Res.string.floating_lyrics_position),
                        options = FloatingLyricsAnchor.entries,
                        selectedOption = settings.floatingLyricsAnchor,
                        optionToString = { anchor ->
                            when (anchor) {
                                FloatingLyricsAnchor.BOTTOM -> stringResource(Res.string.floating_lyrics_position_bottom)
                                FloatingLyricsAnchor.CENTER -> stringResource(Res.string.floating_lyrics_position_center)
                                FloatingLyricsAnchor.TOP -> stringResource(Res.string.floating_lyrics_position_top)
                            }
                        },
                        onOptionSelected = { settings.floatingLyricsAnchor = it },
                    ),
                    listChooserSettingsItem(
                        title = stringResource(Res.string.floating_lyrics_second_line),
                        options = FloatingLyricsSecondLine.entries,
                        selectedOption = settings.floatingLyricsSecondLine,
                        optionToString = { line ->
                            when (line) {
                                FloatingLyricsSecondLine.NEXT_LINE -> stringResource(Res.string.floating_lyrics_second_line_next)
                                FloatingLyricsSecondLine.TRANSLATION -> stringResource(Res.string.floating_lyrics_second_line_translation)
                                FloatingLyricsSecondLine.NONE -> stringResource(Res.string.none)
                            }
                        },
                        onOptionSelected = { settings.floatingLyricsSecondLine = it },
                    ),
                    switchSettingsItem(
                        title = stringResource(Res.string.floating_lyrics_background),
                        description = stringResource(Res.string.floating_lyrics_background_desc),
                        checked = settings.floatingLyricsBackground,
                        onCheckedChange = { settings.floatingLyricsBackground = it },
                    ),
                    switchSettingsItem(
                        title = stringResource(Res.string.floating_lyrics_hide_when_paused),
                        checked = settings.floatingLyricsHideWhenPaused,
                        onCheckedChange = { settings.floatingLyricsHideWhenPaused = it },
                    ),
                ),
        )
        SettingsSubScreenGroup {
            Column {
                SliderRow(
                    title = stringResource(Res.string.lyrics_text_size),
                    valueLabel = style.textSizeSp.roundToInt().toString(),
                    value = style.textSizeSp,
                    range = FloatingLyricsTextSizeRange,
                    isFirst = true,
                ) { settings.floatingLyricsTextSize = it.roundToInt().toFloat() }
                SliderRow(
                    title = stringResource(Res.string.floating_lyrics_opacity),
                    valueLabel = percent(style.opacity),
                    description =
                        if (maxOpacity < 1f) stringResource(Res.string.floating_lyrics_opacity_limit, percent(maxOpacity)) else null,
                    value = style.opacity,
                    range = MIN_FLOATING_LYRICS_OPACITY..maxOf(maxOpacity, MIN_FLOATING_LYRICS_OPACITY),
                ) { settings.floatingLyricsOpacity = it }
                SliderRow(
                    title = stringResource(Res.string.floating_lyrics_offset),
                    valueLabel = percent(style.offset),
                    value = style.offset,
                    range = FloatingLyricsOffsetRange,
                    enabled = style.anchor != FloatingLyricsAnchor.CENTER,
                    isLast = true,
                ) { settings.floatingLyricsOffset = it }
            }
        }
    }
}

/** A stand-in for a game screen that draws the real overlay view. */
@Composable
private fun FloatingLyricsPreview(style: FloatingLyricsStyle) {
    val line = stringResource(Res.string.floating_lyrics_preview_line)
    val frame =
        FloatingLyricsFrame(
            text = line,
            sungLength = line.length / 2,
            translation = stringResource(Res.string.floating_lyrics_preview_translation),
            nextText = stringResource(Res.string.floating_lyrics_preview_next),
        )
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(colors.primaryContainer, colors.tertiaryContainer)))
            .aspectRatio(16f / 9f),
    ) {
        val offset = maxHeight * style.offset
        AndroidView(
            factory = ::FloatingLyricsView,
            update = { it.render(frame, style) },
            modifier =
                Modifier
                    .align(
                        when (style.anchor) {
                            FloatingLyricsAnchor.BOTTOM -> Alignment.BottomCenter
                            FloatingLyricsAnchor.CENTER -> Alignment.Center
                            FloatingLyricsAnchor.TOP -> Alignment.TopCenter
                        },
                    ).padding(
                        top = if (style.anchor == FloatingLyricsAnchor.TOP) offset else 0.dp,
                        bottom = if (style.anchor == FloatingLyricsAnchor.BOTTOM) offset else 0.dp,
                    ).alpha(style.opacity),
        )
    }
}

@Composable
private fun SliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    description: String? = null,
    enabled: Boolean = true,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    onValueChange: (Float) -> Unit,
) {
    Box(Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(segmentedGroupShape(isFirst, isLast, pressed = false))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Text(valueLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (description != null) {
                Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            val state = remember(range) { SliderState(value = value, trackRange = range) }
            state.value = value
            Slider(
                state = state,
                onValueChange = onValueChange,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = title },
            )
        }
    }
}

@Composable
private fun percent(fraction: Float): String = (fraction * 100).roundToInt().toString() + stringResource(Res.string.percent_symbol)

private fun appInfoIntent(context: Context): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
