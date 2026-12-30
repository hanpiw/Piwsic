package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.memphis.Memphis
import com.metrolist.shared.ui.memphis.RoundedCornerShape
import com.metrolist.shared.ui.memphis.Surface

/** [container] wraps only the visible row, inside the margins and gap added here. */
@Composable
fun GroupedListItem(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    isCurrent: Boolean = false,
    container: @Composable (@Composable () -> Unit) -> Unit = { it() },
    content: @Composable () -> Unit,
) {
    val topRadius = if (index == 0) 16.dp else 4.dp
    val bottomRadius = if (index == count - 1) 16.dp else 4.dp

    val shape = RoundedCornerShape(topStart = topRadius, topEnd = topRadius, bottomStart = bottomRadius, bottomEnd = bottomRadius)
    val colors =
        animateCurrentSongColors(
            isCurrent = isCurrent,
            container = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        )

    // Leaves room for the hard shadow.
    Box(modifier.padding(end = Memphis.ShadowOffset, bottom = if (index < count - 1) 10.dp else Memphis.ShadowOffset)) {
        CompositionLocalProvider(LocalSwipeRowShape provides shape) {
            container {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = shape,
                    color = colors.container,
                    content = content,
                )
            }
        }
    }
}
