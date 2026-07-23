package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.camera.CameraUiEvent
import com.xaesthetic.app.presentation.camera.CameraUiState
import com.xaesthetic.app.presentation.camera.PreviewHintUiState
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.cameraColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CameraQuickBar(
    state: CameraUiState,
    onClose: () -> Unit,
    onEvent: (CameraUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = XAestheticSpacing.spaceMd, vertical = XAestheticSpacing.spaceSm),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuickBarIconButton(
            onClick = onClose,
            contentDescription = "Thoát",
            active = false,
            activeColor = colors.active,
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = null,
                tint = colors.textPrimary,
                modifier = Modifier.size(20.dp),
            )
        }

        QuickBarIconButton(
            onClick = { onEvent(CameraUiEvent.FlashClicked) },
            contentDescription = "Flash",
            active = state.flashMode.showsActiveHighlight(),
            activeColor = colors.active,
            enabled = state.cameraCapabilities.flashSupported,
        ) {
            FlashModeIcon(
                flashMode = state.flashMode,
                iconSize = 20.dp,
                enabled = state.cameraCapabilities.flashSupported,
            )
        }

        QuickBarIconButton(
            onClick = { onEvent(CameraUiEvent.HorizonClicked) },
            contentDescription = "Horizon",
            active = state.horizonEnabled,
            activeColor = colors.active,
        ) {
            Icon(
                imageVector = Icons.Default.Straighten,
                contentDescription = null,
                tint = if (state.horizonEnabled) colors.active else colors.textPrimary,
                modifier = Modifier.size(20.dp),
            )
        }

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (state.gridActive) colors.active.copy(alpha = 0.18f) else colors.surfaceSoft,
                )
                .combinedClickable(
                    onClick = { onEvent(CameraUiEvent.GridToggled) },
                    onLongClick = { onEvent(CameraUiEvent.GridLongPressed) },
                ),
            contentAlignment = Alignment.Center,
        ) {
            CompositionGuideIcon(
                guide = if (state.gridActive) state.compositionGuide else null,
                tint = if (state.gridActive) colors.active else colors.textPrimary,
                modifier = Modifier.size(20.dp),
            )
        }

        val styleActive = !state.captureStyle.isNone
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (styleActive) colors.primary.copy(alpha = 0.18f) else colors.surfaceSoft,
                )
                .combinedClickable(
                    onClick = { onEvent(CameraUiEvent.StyleClicked) },
                    onLongClick = { onEvent(CameraUiEvent.StyleLongPressed) },
                ),
            contentAlignment = Alignment.Center,
        ) {
            CaptureStyleIcon(
                style = state.captureStyle,
                contentDescription = "Phong cách chụp: ${state.captureStyle.displayName}",
                tint = if (styleActive) {
                    colors.primary
                } else {
                    colors.textPrimary
                },
                modifier = Modifier.size(24.dp),
            )
        }

        QuickBarIconButton(
            onClick = { onEvent(CameraUiEvent.AiCoachToggled) },
            contentDescription = "AI Coach",
            active = state.aiCoachActive,
            activeColor = colors.primary,
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = when (state.previewHintState) {
                    is PreviewHintUiState.Error -> colors.danger
                    PreviewHintUiState.Requesting, is PreviewHintUiState.Success -> colors.primary
                    PreviewHintUiState.Idle -> colors.textPrimary
                },
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun QuickBarIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    active: Boolean,
    activeColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = cameraColors

    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(
                when {
                    active -> activeColor.copy(alpha = 0.18f)
                    enabled -> colors.surfaceSoft
                    else -> colors.surfaceSoft.copy(alpha = 0.45f)
                },
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
