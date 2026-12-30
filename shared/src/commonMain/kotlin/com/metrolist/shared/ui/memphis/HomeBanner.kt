/**
 * Piwsic, a fork of Metrolist
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.memphis

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.home_banner_afternoon
import com.metrolist.shared.generated.resources.home_banner_evening
import com.metrolist.shared.generated.resources.home_banner_morning
import com.metrolist.shared.generated.resources.home_banner_night
import com.metrolist.shared.generated.resources.home_banner_question
import com.metrolist.shared.generated.resources.logo_foreground
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

/** The banner that opens the home page: cyan with black dots. Text sits on its own boxes, clear of the pattern. */
@Composable
fun HomeBanner(modifier: Modifier = Modifier) {
    val accents = LocalMemphisAccents.current.colors
    val scheme = MaterialTheme.colorScheme
    val hour =
        Clock.System
            .now()
            .toLocalDateTime(TimeZoneContext.System.currentTimeZone())
            .hour
    val greeting =
        when (hour) {
            in 4..10 -> Res.string.home_banner_morning
            in 11..14 -> Res.string.home_banner_afternoon
            in 15..18 -> Res.string.home_banner_evening
            else -> Res.string.home_banner_night
        }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .memphisBox(fill = accents[1], shadow = accents[0])
                .memphisDots(accents[1], Memphis.Ink)
                .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f, fill = false)) {
            BannerLabel(stringResource(greeting), MaterialTheme.typography.headlineMedium, scheme.surfaceContainer, scheme.onSurface)
            BannerLabel(
                text = stringResource(Res.string.home_banner_question),
                style = MaterialTheme.typography.titleMedium,
                fill = scheme.secondaryContainer,
                color = scheme.onSecondaryContainer,
                modifier = Modifier.offset(x = 14.dp, y = (-3).dp),
            )
        }
        Image(painterResource(Res.drawable.logo_foreground), contentDescription = null, modifier = Modifier.size(92.dp))
    }
}

@Composable
private fun BannerLabel(
    text: String,
    style: TextStyle,
    fill: Color,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = style,
        color = color,
        modifier = modifier.memphisBox(fill, raised = false).background(fill).padding(horizontal = 12.dp, vertical = 6.dp),
    )
}
