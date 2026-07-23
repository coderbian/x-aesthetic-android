package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.domain.PreviewCompositionGuide
import com.xaesthetic.app.domain.PreviewHintResult
import com.xaesthetic.app.domain.PreviewProfessionalSettings
import com.xaesthetic.app.presentation.camera.PreviewHintUiState
import com.xaesthetic.app.presentation.camera.formatShutterSpeed
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun PreviewHintOverlay(
    state: PreviewHintUiState,
    isProfessionalMode: Boolean,
    onDismiss: () -> Unit,
    onApplyAll: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        PreviewHintUiState.Idle -> Unit
        PreviewHintUiState.Requesting -> PreviewHintLoadingCard(modifier = modifier)
        is PreviewHintUiState.Success -> PreviewHintMessageCard(
            result = state.result,
            isProfessionalMode = isProfessionalMode,
            onDismiss = onDismiss,
            onApplyAll = onApplyAll,
            onReject = onReject,
            modifier = modifier,
        )
        is PreviewHintUiState.Error -> PreviewHintErrorCard(
            message = state.message,
            onDismiss = onDismiss,
            modifier = modifier,
        )
    }
}

@Composable
private fun PreviewHintLoadingCard(modifier: Modifier = Modifier) {
    val colors = cameraColors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = XAestheticSpacing.spaceMd, vertical = XAestheticSpacing.spaceSm)
            .background(colors.surface.copy(alpha = 0.88f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = colors.primary,
                strokeWidth = 2.dp,
            )
            Text(
                text = "Đang phân tích khung hình…",
                color = colors.textPrimary,
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
private fun PreviewHintMessageCard(
    result: PreviewHintResult,
    isProfessionalMode: Boolean,
    onDismiss: () -> Unit,
    onApplyAll: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = XAestheticSpacing.spaceMd, vertical = XAestheticSpacing.spaceSm)
            .background(colors.surface.copy(alpha = 0.92f), RoundedCornerShape(16.dp))
            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = "Gợi ý AI",
                color = colors.primary,
                style = XAestheticTextStyle.bodyStrong.copy(fontSize = 13.sp),
                modifier = Modifier.padding(top = 2.dp),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Đóng gợi ý",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = result.message,
            color = colors.textPrimary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(end = 8.dp),
        )

        result.recommendedCompositionGuide?.let { guide ->
            Text(
                text = "Bố cục đề xuất  •  ${guide.displayLabel()}",
                color = colors.info,
                style = XAestheticTextStyle.bodyStrong.copy(fontSize = 12.sp),
                modifier = Modifier.padding(top = 10.dp, end = 8.dp),
            )
        }

        result.professionalSettings?.takeIf { it.hasAnyValue }?.let { settings ->
            Text(
                text = "Thông số PROFESSIONAL đề xuất",
                color = colors.textSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 10.dp),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 4.dp, end = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                settings.displayValues().forEach { value ->
                    Text(
                        text = value,
                        color = colors.textPrimary,
                        fontSize = 10.sp,
                        modifier = Modifier
                            .background(colors.surfaceSoft, RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 0.dp),
                    )
                }
            }
            if (!isProfessionalMode) {
                Text(
                    text = "Chuyển sang PROFESSIONAL để áp dụng các thông số này.",
                    color = colors.warning,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 6.dp, end = 8.dp),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, end = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onReject,
                    modifier = Modifier.height(36.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                ) {
                    Text("Từ chối", color = colors.textSecondary, fontSize = 12.sp)
                }
                Button(
                    onClick = onApplyAll,
                    enabled = isProfessionalMode,
                    modifier = Modifier.height(36.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.textPrimary,
                        disabledContainerColor = colors.surfaceSoft,
                        disabledContentColor = colors.textDisabled,
                    ),
                ) {
                    Text("Áp dụng", fontSize = 12.sp)
                }
            }
        }
    }
}

private fun PreviewProfessionalSettings.displayValues(): List<String> = buildList {
    iso?.let { add("ISO $it") }
    exposureTimeNs?.let { add("S ${it.formatShutterSpeed()}") }
    exposureCompensation?.let { add("EV %+.1f".format(it)) }
    whiteBalanceTemperatureKelvin?.let { add("WB ${it}K") }
        ?: whiteBalanceMode?.let { add("WB ${it.label}") }
}

private fun PreviewCompositionGuide.displayLabel(): String = when (this) {
    PreviewCompositionGuide.RULE_OF_THIRDS -> "Quy tắc 1/3"
    PreviewCompositionGuide.DIAGONAL -> "Đường chéo"
    PreviewCompositionGuide.TRIANGLE -> "Tam giác"
    PreviewCompositionGuide.L_SHAPE -> "Đường chữ L"
    PreviewCompositionGuide.RADIAL -> "Đường tỏa"
    PreviewCompositionGuide.CIRCLE -> "Đường tròn"
    PreviewCompositionGuide.CENTERED -> "Chính giữa"
}

@Composable
private fun PreviewHintErrorCard(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = XAestheticSpacing.spaceMd, vertical = XAestheticSpacing.spaceSm)
            .background(colors.surface.copy(alpha = 0.92f), RoundedCornerShape(16.dp))
            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = "Không lấy được gợi ý",
                color = colors.danger,
                style = XAestheticTextStyle.bodyStrong.copy(fontSize = 13.sp),
                modifier = Modifier.padding(top = 2.dp),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Đóng",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = message,
            color = colors.textSecondary,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )
    }
}
