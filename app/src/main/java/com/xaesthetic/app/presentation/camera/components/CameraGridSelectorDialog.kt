package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridOff
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.camera.CompositionGuide
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraGridSelectorDialog(
    selected: CompositionGuide?,
    onSelected: (CompositionGuide?) -> Unit,
    onDismiss: () -> Unit,
) {
    CameraOverlayModal(
        title = "Grid",
        onDismiss = onDismiss,
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Grid Type",
                    style = XAestheticTextStyle.sectionTitle,
                    color = cameraColors.textPrimary,
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = cameraColors.textSecondary,
                    )
                }
            }

            GridOptionRow(
                title = "Off",
                subtitle = "Tắt lưới",
                icon = Icons.Default.GridOff,
                isSelected = selected == null,
                onClick = { onSelected(null) },
            )

            CompositionGuide.entries.forEach { guide ->
                GridOptionRow(
                    title = guide.title,
                    subtitle = guide.subtitle,
                    icon = Icons.Default.GridOn,
                    isSelected = guide == selected,
                    onClick = { onSelected(guide) },
                )
            }
        }
    }
}

@Composable
private fun GridOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = cameraColors
    val borderColor = if (isSelected) colors.active.copy(alpha = 0.5f) else colors.divider
    val backgroundColor = if (isSelected) colors.active.copy(alpha = 0.08f) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(XAestheticSpacing.spaceMd),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.surfaceSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) colors.active else colors.textSecondary,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = XAestheticSpacing.spaceMd),
        ) {
            Text(
                text = title,
                style = XAestheticTextStyle.bodyStrong,
                color = colors.textPrimary,
            )
            Text(
                text = subtitle,
                style = XAestheticTextStyle.caption,
                color = colors.textSecondary,
            )
        }
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(colors.active),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = colors.background,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
