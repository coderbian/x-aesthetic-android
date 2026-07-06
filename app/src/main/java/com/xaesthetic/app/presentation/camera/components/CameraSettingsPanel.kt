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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Grid3x3
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.camera.AspectRatio
import com.xaesthetic.app.presentation.camera.CameraFunctionTrayEvent
import com.xaesthetic.app.presentation.camera.CameraFunctionTrayState
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraSettingsPanel(
    state: CameraFunctionTrayState,
    onEvent: (CameraFunctionTrayEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = XAestheticSpacing.spaceMd),
        shape = XAestheticShapes.card,
        color = colors.surfaceTranslucent,
    ) {
        Column(
            modifier = Modifier.padding(XAestheticSpacing.spaceMd),
            verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceMd),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
                Text(
                    text = "Tỷ lệ khung hình",
                    style = XAestheticTextStyle.caption,
                    color = colors.textSecondary,
                )
                CameraSegmentedControl(
                    options = AspectRatio.entries,
                    selected = state.aspectRatio,
                    onSelected = { onEvent(CameraFunctionTrayEvent.AspectRatioSelected(it)) },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
                Text(
                    text = "Composition",
                    style = XAestheticTextStyle.caption,
                    color = colors.textSecondary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceSoft)
                        .clickable { onEvent(CameraFunctionTrayEvent.CompositionPickerOpened) }
                        .padding(XAestheticSpacing.spaceMd),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompositionIconBox(
                        borderColor = colors.active.copy(alpha = 0.5f),
                        iconTint = colors.active,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = XAestheticSpacing.spaceMd),
                    ) {
                        Text(
                            text = state.compositionGuide.title,
                            style = XAestheticTextStyle.bodyStrong,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = state.compositionGuide.subtitle,
                            style = XAestheticTextStyle.caption,
                            color = colors.textSecondary,
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = colors.textSecondary,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm)) {
                Text(
                    text = "Guides",
                    style = XAestheticTextStyle.caption,
                    color = colors.textSecondary,
                )
                CameraToggleRow(
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Straighten,
                            contentDescription = null,
                            tint = colors.active,
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    title = "Horizon",
                    subtitle = "Hiển thị đường chân trời",
                    checked = state.guideToggles.showHorizon,
                    onCheckedChange = { onEvent(CameraFunctionTrayEvent.HorizonGuideToggled(it)) },
                )
                CameraToggleRow(
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Grid3x3,
                            contentDescription = null,
                            tint = colors.active,
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    title = "Composition Guide",
                    subtitle = "Hiển thị lưới/bố cục đã chọn",
                    checked = state.guideToggles.showCompositionGuide,
                    onCheckedChange = { onEvent(CameraFunctionTrayEvent.CompositionGuideToggled(it)) },
                )
                CameraToggleRow(
                    icon = {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    title = "AI Coach",
                    subtitle = "Nhận gợi ý và chấm điểm ảnh",
                    checked = state.guideToggles.showAiCoach,
                    onCheckedChange = { onEvent(CameraFunctionTrayEvent.AiCoachGuideToggled(it)) },
                    accentPrimary = true,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onEvent(CameraFunctionTrayEvent.AdvancedSettingsOpened) }
                    .padding(top = XAestheticSpacing.spaceSm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Advanced",
                    style = XAestheticTextStyle.bodyStrong,
                    color = colors.textPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = XAestheticSpacing.spaceMd),
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun CompositionIconBox(
    borderColor: Color,
    iconTint: Color,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, borderColor, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Grid3x3,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp),
        )
    }
}
