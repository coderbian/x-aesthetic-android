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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.camera.CompositionGuide
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors

private val RowIconSize = 36.dp
private val RowIconGlyphSize = 22.dp
private val RowVerticalPadding = 10.dp
private val RowHorizontalPadding = 12.dp

@Composable
fun CameraGridSelectorDialog(
    selected: CompositionGuide?,
    onSelected: (CompositionGuide?) -> Unit,
    onDismiss: () -> Unit,
) {
    CameraOverlayModal(
        title = "Composition Guide",
        onDismiss = onDismiss,
        scrimAlpha = 0.18f,
        scrimColor = Color(0xFFD0D0D0),
        panelAlpha = 0.48f,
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
                    text = "Composition Guide",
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
                guide = null,
                isSelected = selected == null,
                onClick = { onSelected(null) },
            )

            // GoldenSpiral, Tunnel, GoldenTriangle, GoldenRectangle tạm thời ẩn
            val visibleGuides = CompositionGuide.entries.filter { it.isVisible }
            visibleGuides.forEach { guide ->
                GridOptionRow(
                    title = guide.title,
                    subtitle = guide.subtitle,
                    guide = guide,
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
    guide: CompositionGuide?,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = cameraColors
    val borderColor = if (isSelected) colors.active.copy(alpha = 0.45f) else colors.divider.copy(alpha = 0.6f)
    val backgroundColor = if (isSelected) colors.active.copy(alpha = 0.12f) else colors.surfaceSoft.copy(alpha = 0.35f)
    val iconTint = if (isSelected) colors.active else colors.textSecondary
    val iconBorderColor = if (isSelected) colors.active.copy(alpha = 0.3f) else colors.divider

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(
                horizontal = RowHorizontalPadding,
                vertical = RowVerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(RowIconSize)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, iconBorderColor, RoundedCornerShape(8.dp))
                .background(colors.surfaceSoft.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center,
        ) {
            CompositionGuideIcon(
                guide = guide,
                tint = iconTint,
                modifier = Modifier.size(RowIconGlyphSize),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = XAestheticSpacing.spaceSm),
        ) {
            Text(
                text = title,
                style = XAestheticTextStyle.bodyStrong.copy(fontSize = 14.sp),
                color = colors.textPrimary,
            )
            Text(
                text = subtitle,
                style = XAestheticTextStyle.caption.copy(fontSize = 11.sp),
                color = colors.textSecondary,
            )
        }
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(colors.active),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = colors.background,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
    }
}
