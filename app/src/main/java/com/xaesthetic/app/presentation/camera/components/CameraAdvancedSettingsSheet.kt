package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.HdrAuto
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoSizeSelectLarge
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.camera.CameraFunctionTrayEvent
import com.xaesthetic.app.presentation.camera.CameraFunctionTrayState
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraAdvancedSettingsSheet(
    state: CameraFunctionTrayState,
    onEvent: (CameraFunctionTrayEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors

    Surface(
        modifier = modifier.fillMaxWidth(0.92f),
        shape = XAestheticShapes.card,
        color = colors.surface,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(XAestheticSpacing.spaceMd),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Advanced",
                    style = XAestheticTextStyle.sectionTitle,
                    color = colors.textPrimary,
                )
                IconButton(onClick = { onEvent(CameraFunctionTrayEvent.AdvancedSettingsClosed) }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close advanced settings",
                        tint = colors.textSecondary,
                    )
                }
            }

            AdvancedSettingRow(
                icon = Icons.Default.Timer,
                title = "Timer",
                subtitle = "Hẹn giờ",
                value = state.timerMode.label,
            )
            AdvancedSettingRow(
                icon = Icons.Default.HdrAuto,
                title = "HDR",
                subtitle = "Tự động",
                value = state.hdrMode.label,
            )
            AdvancedSettingRow(
                icon = Icons.Default.DarkMode,
                title = "Theme",
                subtitle = "Chủ đề",
                value = state.themeMode.label,
            )
            AdvancedSettingRow(
                icon = Icons.Default.FlashOn,
                title = "Flash",
                subtitle = "Tắt",
                value = state.flashMode.label,
            )
            AdvancedSettingRow(
                icon = Icons.Default.PhotoSizeSelectLarge,
                title = "Resolution",
                subtitle = "Độ phân giải",
                value = state.resolutionMode.label,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = XAestheticSpacing.spaceSm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SettingIcon(Icons.Default.LocationOn)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = XAestheticSpacing.spaceMd),
                ) {
                    Text(
                        text = "Location",
                        style = XAestheticTextStyle.bodyStrong,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "Lưu vị trí",
                        style = XAestheticTextStyle.caption,
                        color = colors.textSecondary,
                    )
                }
                Switch(
                    checked = state.saveLocationEnabled,
                    onCheckedChange = { onEvent(CameraFunctionTrayEvent.LocationToggled(it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.background,
                        checkedTrackColor = colors.success,
                        uncheckedThumbColor = colors.textPrimary,
                        uncheckedTrackColor = colors.surfaceSoft,
                    ),
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = XAestheticSpacing.spaceMd),
                color = colors.divider,
            )

            Text(
                text = "Nhiều cài đặt hơn trong mục Chuyên Nghiệp",
                style = XAestheticTextStyle.caption,
                color = colors.active,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AdvancedSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    value: String,
) {
    val colors = cameraColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = XAestheticSpacing.spaceSm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingIcon(icon)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = XAestheticSpacing.spaceMd),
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
        Text(
            text = value,
            style = XAestheticTextStyle.caption,
            color = colors.textSecondary,
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier
                .padding(start = XAestheticSpacing.spaceXs)
                .size(16.dp),
        )
    }
}

@Composable
private fun SettingIcon(icon: ImageVector) {
    val colors = cameraColors
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(colors.surfaceSoft),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textPrimary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun CameraModalScrim(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { /* consume */ },
        ) {
            content()
        }
    }
}
