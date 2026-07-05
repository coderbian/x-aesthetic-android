package com.xaesthetic.app.presentation.design.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.xSurfaceColors

enum class XChipVariant {
    Default,
    Selected,
    Success,
    Warning,
}

@Composable
fun XChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: XChipVariant = XChipVariant.Default,
    enabled: Boolean = true,
) {
    val colors = xSurfaceColors
    val (background, contentColor) = when (variant) {
        XChipVariant.Default -> colors.surfaceSoft to colors.textSecondary
        XChipVariant.Selected -> colors.primarySoft to colors.primary
        XChipVariant.Success -> colors.success.copy(alpha = 0.14f) to colors.success
        XChipVariant.Warning -> colors.warning.copy(alpha = 0.14f) to colors.warning
    }

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = XAestheticShapes.chip,
        color = background,
        enabled = enabled,
        border = if (variant == XChipVariant.Selected) {
            androidx.compose.foundation.BorderStroke(1.dp, colors.primary)
        } else {
            null
        },
    ) {
        Text(
            text = text,
            style = XAestheticTextStyle.caption,
            color = if (enabled) contentColor else colors.textMuted,
            modifier = Modifier.padding(
                horizontal = XAestheticSpacing.spaceMd,
                vertical = XAestheticSpacing.spaceSm,
            ),
        )
    }
}
