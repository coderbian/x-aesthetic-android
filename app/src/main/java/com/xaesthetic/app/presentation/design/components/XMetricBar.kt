package com.xaesthetic.app.presentation.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.xSurfaceColors

@Composable
fun XMetricBar(
    label: String,
    value: Float,
    modifier: Modifier = Modifier,
    maxValue: Float = 1f,
    showValueLabel: Boolean = true,
) {
    val colors = xSurfaceColors
    val normalized = (value / maxValue).coerceIn(0f, 1f)
    val valueLabel = if (maxValue <= 1f) {
        "${(normalized * 100).toInt()}%"
    } else {
        String.format("%.1f", value)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = XAestheticSpacing.spaceXs),
        ) {
            Text(
                text = label,
                style = XAestheticTextStyle.bodyStrong,
                color = colors.textPrimary,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            if (showValueLabel) {
                Text(
                    text = valueLabel,
                    style = XAestheticTextStyle.caption,
                    color = colors.textSecondary,
                    modifier = Modifier.align(Alignment.CenterEnd),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(XAestheticShapes.chip)
                .background(colors.surfaceSoft),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(normalized)
                    .height(8.dp)
                    .clip(XAestheticShapes.chip)
                    .background(colors.primary),
            )
        }
    }
}
