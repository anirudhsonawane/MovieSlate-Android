
package com.anirudh.sdk_application

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TestNumberEdit(
    testNumber: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(2.dp)
    ) {
        Text(
            text = "TEST NUMBER",
            color = SlateLabel,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = testNumber,
            color = SlateValue,
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}
