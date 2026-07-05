package com.xaesthetic.app.presentation.design.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.xSurfaceColors

enum class XIconButtonVariant {
    Primary,
    Soft,
    Ghost,
}

@Composable
fun XIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    variant: XIconButtonVariant = XIconButtonVariant.Soft,
    enabled: Boolean = true,
) {
    val colors = xSurfaceColors
    val (containerColor, contentColor) = when (variant) {
        XIconButtonVariant.Primary -> colors.primary to colors.surfaceElevated
        XIconButtonVariant.Soft -> colors.surfaceSoft to colors.textPrimary
        XIconButtonVariant.Ghost -> colors.surface.copy(alpha = 0f) to colors.textPrimary
    }

    Surface(
        modifier = modifier.size(48.dp),
        shape = XAestheticShapes.iconButton,
        color = containerColor,
        onClick = onClick,
        enabled = enabled,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) contentColor else colors.textMuted,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
