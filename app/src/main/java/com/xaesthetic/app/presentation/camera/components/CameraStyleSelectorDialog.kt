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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.domain.CaptureStyle
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraStyleSelectorDialog(
    selected: CaptureStyle,
    onSelected: (CaptureStyle) -> Unit,
    onDismiss: () -> Unit,
) {
    CameraOverlayModal(
        title = "Phong cách chụp",
        onDismiss = onDismiss,
        scrimAlpha = 0.18f,
        panelAlpha = 0.72f,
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
                    text = "Phong cách chụp",
                    style = XAestheticTextStyle.sectionTitle,
                    color = cameraColors.textPrimary,
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Đóng",
                        tint = cameraColors.textSecondary,
                    )
                }
            }

            CaptureStyle.entries.forEach { style ->
                StyleOptionRow(
                    style = style,
                    isSelected = style == selected,
                    onClick = { onSelected(style) },
                )
            }
        }
    }
}

@Composable
private fun StyleOptionRow(
    style: CaptureStyle,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = cameraColors
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = 1.dp,
                color = if (isSelected) colors.primary.copy(alpha = 0.5f) else colors.divider,
                shape = shape,
            )
            .background(
                if (isSelected) colors.primary.copy(alpha = 0.12f) else colors.surfaceSoft.copy(alpha = 0.35f),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = style.emoji.ifBlank { "—" },
            fontSize = 20.sp,
            modifier = Modifier.size(34.dp),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = XAestheticSpacing.spaceSm),
        ) {
            Text(
                text = style.displayName,
                style = XAestheticTextStyle.bodyStrong.copy(fontSize = 14.sp),
                color = colors.textPrimary,
            )
            Text(
                text = style.description,
                style = XAestheticTextStyle.caption.copy(fontSize = 11.sp),
                color = colors.textSecondary,
            )
        }
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(colors.primary),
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
