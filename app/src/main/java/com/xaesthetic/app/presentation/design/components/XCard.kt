package com.xaesthetic.app.presentation.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.xSurfaceColors

enum class XCardVariant {
    Default,
    Soft,
    Elevated,
}

@Composable
fun XCard(
    modifier: Modifier = Modifier,
    variant: XCardVariant = XCardVariant.Default,
    showBorder: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = xSurfaceColors
    val backgroundColor = when (variant) {
        XCardVariant.Default -> colors.surface
        XCardVariant.Soft -> colors.surfaceSoft
        XCardVariant.Elevated -> colors.surfaceElevated
    }
    val border = if (showBorder) BorderStroke(1.dp, colors.border) else null

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = XAestheticShapes.card,
            color = backgroundColor,
            border = border,
            tonalElevation = if (variant == XCardVariant.Elevated) 2.dp else 0.dp,
        ) {
            Column(
                modifier = Modifier.padding(XAestheticSpacing.spaceMd),
                content = content,
            )
        }
    } else {
        Surface(
            modifier = modifier,
            shape = XAestheticShapes.card,
            color = backgroundColor,
            border = border,
            tonalElevation = if (variant == XCardVariant.Elevated) 2.dp else 0.dp,
        ) {
            Column(
                modifier = Modifier.padding(XAestheticSpacing.spaceMd),
                content = content,
            )
        }
    }
}
