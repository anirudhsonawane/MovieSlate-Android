
package com.anirudh.sdk_application

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity

/**
 * Displays combined Notes content.
 *
 * Longer notes use a smaller font to fit the available width.
 * Multiple lines are supported.
 */
@Composable
fun BottomNoteText(
    text: String,
    modifier: Modifier = Modifier,
    baseFontSize: Int = 18
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        val density = LocalDensity.current
        val availableWidthPx = with(density) {
            maxWidth.toPx()
        }

        // Estimate a readable font size from the longest line.
        val longestLineLength = text
            .lines()
            .maxOfOrNull { it.length }
            ?.coerceAtLeast(1)
            ?: 1

        val estimatedFontSize =
            (availableWidthPx / (longestLineLength * baseFontSize * 0.55f))
                .times(baseFontSize)
                .coerceIn(10f, baseFontSize.toFloat())

        Text(
            text = text,
            color = SlateValue,
            fontSize = estimatedFontSize.sp,
            fontWeight = FontWeight.Bold,
            maxLines = Int.MAX_VALUE,
            overflow = TextOverflow.Clip
        )
    }
}
