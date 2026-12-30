/**
 * Piwsic, a fork of Metrolist
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.memphis

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.lilita_one_regular
import com.metrolist.shared.settings.Settings
import org.jetbrains.compose.resources.Font

/** Piwsic's own colors, or null while the user has chosen wallpaper, artwork or seed colors instead. */
fun memphisColorScheme(darkTheme: Boolean): ColorScheme? =
    when {
        !Settings.shared.memphisColors -> null
        darkTheme -> if (Settings.shared.usesHighContrast) HighContrastDark else MemphisDarkColorScheme
        else -> if (Settings.shared.usesHighContrast) HighContrastLight else MemphisLightColorScheme
    }

private val HighContrastLight by lazy { MemphisLightColorScheme.withStrongText() }
private val HighContrastDark by lazy { MemphisDarkColorScheme.withStrongText() }

/** The shapes are already black on bright; only the colored and gray text moves closer to the ink. */
private fun ColorScheme.withStrongText() =
    copy(
        primary = lerp(primary, ink, 0.4f),
        secondary = lerp(secondary, ink, 0.4f),
        tertiary = lerp(tertiary, ink, 0.4f),
        error = lerp(error, ink, 0.4f),
        onSurfaceVariant = onSurface,
        outlineVariant = ink,
    )

/** Gives shadows and patterns the accents that belong to [scheme]. */
@Composable
fun MemphisAccentsProvider(
    scheme: ColorScheme,
    content: @Composable () -> Unit,
) {
    val accents =
        if (scheme === MemphisLightColorScheme || scheme === MemphisDarkColorScheme || Settings.shared.memphisColors) {
            DefaultMemphisAccents
        } else {
            remember(scheme) { memphisAccentsFrom(scheme) }
        }
    CompositionLocalProvider(LocalMemphisAccents provides accents, content = content)
}

/** Lilita One has a single weight. Claiming it for bold too keeps the system from thickening it artificially. */
@Composable
fun memphisDisplayFont(): FontFamily {
    val regular = Font(Res.font.lilita_one_regular, FontWeight.Normal)
    val black = Font(Res.font.lilita_one_regular, FontWeight.Black)
    return remember(regular, black) { FontFamily(regular, black) }
}

/** Headings, titles and buttons in [font]; longer text keeps the font it had. */
fun Typography.withDisplayFont(font: FontFamily): Typography {
    fun TextStyle.display() = copy(fontFamily = font, letterSpacing = letterSpacing * 0.5f)
    return copy(
        displayLarge = displayLarge.display(),
        displayMedium = displayMedium.display(),
        displaySmall = displaySmall.display(),
        headlineLarge = headlineLarge.display(),
        headlineMedium = headlineMedium.display(),
        headlineSmall = headlineSmall.display(),
        titleLarge = titleLarge.display(),
        titleMedium = titleMedium.display(),
        titleSmall = titleSmall.display(),
        labelLarge = labelLarge.display(),
        displayLargeEmphasized = displayLargeEmphasized.display(),
        displayMediumEmphasized = displayMediumEmphasized.display(),
        displaySmallEmphasized = displaySmallEmphasized.display(),
        headlineLargeEmphasized = headlineLargeEmphasized.display(),
        headlineMediumEmphasized = headlineMediumEmphasized.display(),
        headlineSmallEmphasized = headlineSmallEmphasized.display(),
        titleLargeEmphasized = titleLargeEmphasized.display(),
        titleMediumEmphasized = titleMediumEmphasized.display(),
        titleSmallEmphasized = titleSmallEmphasized.display(),
        labelLargeEmphasized = labelLargeEmphasized.display(),
    )
}
