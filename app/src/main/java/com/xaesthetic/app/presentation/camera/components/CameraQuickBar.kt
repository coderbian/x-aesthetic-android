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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.camera.CameraUiEvent
import com.xaesthetic.app.presentation.camera.CameraUiState
import com.xaesthetic.app.presentation.camera.FlashMode
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.cameraColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CameraQuickBar(
    state: CameraUiState,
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
            onClick = { onEvent(CameraUiEvent.FlashClicked) },
            contentDescription = "Flash",
            active = state.flashMode != FlashMode.Off,
            activeColor = colors.active,
        ) {
            Icon(
                imageVector = when (state.flashMode) {
                    FlashMode.Off -> Icons.Default.FlashOff
                    FlashMode.On, FlashMode.Auto -> Icons.Default.FlashOn
                },
                contentDescription = null,
                tint = if (state.flashMode != FlashMode.Off) colors.active else colors.textPrimary,
                modifier = Modifier.size(24.dp),
            )
        }

        QuickBarTextChip(
            label = state.aspectRatio.label,
            active = state.activeOverlay != null && state.aspectRatio.label.isNotEmpty(),
            onClick = { onEvent(CameraUiEvent.AspectRatioClicked) },
        )

        Box(
            modifier = Modifier
                .size(48.dp)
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
            Icon(
                imageVector = Icons.Default.GridOn,
                contentDescription = "Grid",
                tint = if (state.gridActive) colors.active else colors.textPrimary,
                modifier = Modifier.size(24.dp),
            )
        }

        QuickBarIconButton(
            onClick = { onEvent(CameraUiEvent.AiCoachToggled) },
            contentDescription = "AI Coach",
            active = state.aiCoachEnabled,
            activeColor = colors.primary,
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = if (state.aiCoachEnabled) colors.primary else colors.textPrimary,
                modifier = Modifier.size(24.dp),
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
    content: @Composable () -> Unit,
) {
    val colors = cameraColors

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (active) activeColor.copy(alpha = 0.18f) else colors.surfaceSoft)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun QuickBarTextChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val colors = cameraColors

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) colors.active.copy(alpha = 0.18f) else colors.surfaceSoft)
            .combinedClickable(onClick = onClick)
            .padding(horizontal = XAestheticSpacing.spaceMd, vertical = XAestheticSpacing.spaceSm),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (active) colors.active else colors.textPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
