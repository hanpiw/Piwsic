/*
 * Piwsic, a fork of Metrolist (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.memphis

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.currentCompositeKeyHashCode
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import kotlin.math.abs

object Memphis {
    val Ink = Color(0xFF121212)
    val Paper = Color(0xFFFFF6E0)
    val Pink = Color(0xFFFF6FAE)
    val Cyan = Color(0xFF35D4E8)
    val Yellow = Color(0xFFFFD43B)
    val Purple = Color(0xFF9B6BFF)

    val Outline = 2.5.dp
    val ShadowOffset = 4.dp
}

/** The four accents behind shadows and the backdrop. Other palettes (wallpaper, artwork, picked color) supply their own. */
@Immutable
class MemphisAccents(
    val colors: List<Color>,
)

internal val DefaultMemphisAccents = MemphisAccents(listOf(Memphis.Pink, Memphis.Cyan, Memphis.Yellow, Memphis.Purple))

val LocalMemphisAccents = staticCompositionLocalOf { DefaultMemphisAccents }

fun memphisAccentsFrom(scheme: ColorScheme) =
    MemphisAccents(listOf(scheme.primary, scheme.tertiary, scheme.secondaryContainer, scheme.inversePrimary))

val MemphisLightColorScheme =
    lightColorScheme(
        primary = Color(0xFF6A2BD9),
        onPrimary = Color.White,
        primaryContainer = Memphis.Cyan,
        onPrimaryContainer = Memphis.Ink,
        inversePrimary = Color(0xFFC9A9FF),
        secondary = Color(0xFF006B78),
        onSecondary = Color.White,
        secondaryContainer = Memphis.Yellow,
        onSecondaryContainer = Memphis.Ink,
        tertiary = Color(0xFFC2185B),
        onTertiary = Color.White,
        tertiaryContainer = Memphis.Pink,
        onTertiaryContainer = Memphis.Ink,
        background = Memphis.Paper,
        onBackground = Memphis.Ink,
        surface = Memphis.Paper,
        onSurface = Memphis.Ink,
        surfaceVariant = Color(0xFFFFE9B8),
        onSurfaceVariant = Color(0xFF4B4258),
        surfaceTint = Color(0xFF6A2BD9),
        inverseSurface = Memphis.Ink,
        inverseOnSurface = Memphis.Paper,
        error = Color(0xFFC62033),
        onError = Color.White,
        errorContainer = Color(0xFFFFB3AE),
        onErrorContainer = Memphis.Ink,
        outline = Memphis.Ink,
        outlineVariant = Memphis.Ink,
        scrim = Color.Black,
        surfaceBright = Color.White,
        surfaceDim = Color(0xFFF2E6C6),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFFFFCF3),
        surfaceContainer = Color.White,
        surfaceContainerHigh = Color.White,
        surfaceContainerHighest = Color(0xFFFFEFC4),
    )

val MemphisDarkColorScheme =
    darkColorScheme(
        primary = Memphis.Cyan,
        onPrimary = Memphis.Ink,
        primaryContainer = Color(0xFF6A2BD9),
        onPrimaryContainer = Color.White,
        inversePrimary = Color(0xFF6A2BD9),
        secondary = Memphis.Yellow,
        onSecondary = Memphis.Ink,
        secondaryContainer = Memphis.Yellow,
        onSecondaryContainer = Memphis.Ink,
        tertiary = Memphis.Pink,
        onTertiary = Memphis.Ink,
        tertiaryContainer = Memphis.Pink,
        onTertiaryContainer = Memphis.Ink,
        background = Color(0xFF1A1428),
        onBackground = Memphis.Paper,
        surface = Color(0xFF1A1428),
        onSurface = Memphis.Paper,
        surfaceVariant = Color(0xFF3A2F55),
        onSurfaceVariant = Color(0xFFD8CDEB),
        surfaceTint = Memphis.Cyan,
        inverseSurface = Memphis.Paper,
        inverseOnSurface = Memphis.Ink,
        error = Color(0xFFFF8A80),
        onError = Memphis.Ink,
        errorContainer = Color(0xFF93203A),
        onErrorContainer = Color.White,
        outline = Memphis.Paper,
        outlineVariant = Color(0xFF6B5E86),
        scrim = Color.Black,
        surfaceBright = Color(0xFF423660),
        surfaceDim = Color(0xFF140F20),
        surfaceContainerLowest = Color(0xFF140F20),
        surfaceContainerLow = Color(0xFF221A35),
        surfaceContainer = Color(0xFF2A2140),
        surfaceContainerHigh = Color(0xFF33294D),
        surfaceContainerHighest = Color(0xFF3D325A),
    )

/** The outline color: black on light surfaces, cream on dark ones, where black would vanish. */
val ColorScheme.ink: Color
    get() = if (surface.luminance() > 0.5f) Memphis.Ink else Memphis.Paper

/** An accent that differs from [fill]. Each place in the composition keeps its own, so neighbours vary. */
@Composable
internal fun memphisShadowColor(fill: Color): Color {
    val accents = LocalMemphisAccents.current.colors
    // Keys of neighbours often share their low bits, so spread them before picking.
    val start = ((currentCompositeKeyHashCode.toLong().toULong() * SPREAD shr 32) % accents.size.toULong()).toInt()
    return accents.indices.map { accents[(start + it) % accents.size] }.firstOrNull { it.isFarFrom(fill) } ?: MaterialTheme.colorScheme.ink
}

private fun Color.isFarFrom(other: Color): Boolean {
    val mine = hueDegrees()
    val theirs = other.hueDegrees()
    // A pale purple shadow under a deep purple button would read as the same color.
    if (mine != null && theirs != null) return abs((mine - theirs + 540f) % 360f - 180f) > 30f
    return abs(red - other.red) + abs(green - other.green) + abs(blue - other.blue) > 0.55f
}

private const val SPREAD = 0x9E3779B97F4A7C15uL

/** The hue, or null for colors too gray to have a clear one. */
private fun Color.hueDegrees(): Float? {
    val high = maxOf(red, green, blue)
    val spread = high - minOf(red, green, blue)
    if (spread < 0.3f) return null
    val sixth =
        when (high) {
            red -> (green - blue) / spread
            green -> (blue - red) / spread + 2f
            else -> (red - green) / spread + 4f
        }
    return (sixth * 60f + 360f) % 360f
}
