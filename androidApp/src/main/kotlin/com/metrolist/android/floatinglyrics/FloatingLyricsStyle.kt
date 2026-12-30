package com.metrolist.android.floatinglyrics

import android.content.Context
import android.hardware.input.InputManager
import android.os.Build
import com.metrolist.shared.settings.FloatingLyricsAnchor
import com.metrolist.shared.settings.FloatingLyricsSecondLine
import com.metrolist.shared.settings.MIN_FLOATING_LYRICS_OPACITY
import com.metrolist.shared.settings.Settings

internal data class FloatingLyricsStyle(
    val anchor: FloatingLyricsAnchor,
    val offset: Float,
    val textSizeSp: Float,
    val opacity: Float,
    val hasBackground: Boolean,
    val secondLine: FloatingLyricsSecondLine,
) {
    companion object {
        fun fromSettings(maxOpacity: Float): FloatingLyricsStyle =
            with(Settings.shared) {
                FloatingLyricsStyle(
                    anchor = floatingLyricsAnchor,
                    offset = floatingLyricsOffset,
                    textSizeSp = floatingLyricsTextSize,
                    opacity = floatingLyricsOpacity.coerceIn(minOf(MIN_FLOATING_LYRICS_OPACITY, maxOpacity), maxOpacity),
                    hasBackground = floatingLyricsBackground,
                    secondLine = floatingLyricsSecondLine,
                )
            }
    }
}

/**
 * Android 12 and later drop touches that land under another app's overlay when its window is more opaque than this, even
 * if the overlay itself takes no touches.
 */
internal fun maxFloatingLyricsOpacity(context: Context): Float =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(InputManager::class.java)?.maximumObscuringOpacityForTouch ?: DEFAULT_MAX_OBSCURING_OPACITY
    } else {
        1f
    }

private const val DEFAULT_MAX_OBSCURING_OPACITY = 0.8f
