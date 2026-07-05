package com.xaesthetic.app.presentation.design.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.xSurfaceColors
import java.util.Locale

enum class XScoreBadgeSize {
    Small,
    Medium,
    Large,
}

@Composable
fun XScoreBadge(
    score: Float,
    modifier: Modifier = Modifier,
    label: String? = null,
    size: XScoreBadgeSize = XScoreBadgeSize.Medium,
) {
    val colors = xSurfaceColors
    val scoreTextSize = when (size) {
        XScoreBadgeSize.Small -> 18.sp
        XScoreBadgeSize.Medium -> 28.sp
        XScoreBadgeSize.Large -> 36.sp
    }
    val horizontalPadding = when (size) {
        XScoreBadgeSize.Small -> XAestheticSpacing.spaceSm
        XScoreBadgeSize.Medium -> XAestheticSpacing.spaceMd
        XScoreBadgeSize.Large -> XAestheticSpacing.spaceLg
    }

    Surface(
        modifier = modifier,
        shape = XAestheticShapes.card,
        color = colors.primarySoft,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = horizontalPadding, vertical = XAestheticSpacing.spaceSm),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = String.format(Locale.US, "%.1f", score),
                color = colors.primary,
                fontSize = scoreTextSize,
                fontWeight = FontWeight.SemiBold,
            )
            if (label != null) {
                Text(
                    text = label,
                    color = colors.textMuted,
                    style = XAestheticTextStyle.caption,
                    modifier = Modifier.padding(top = XAestheticSpacing.spaceXs),
                )
            }
        }
    }
}
