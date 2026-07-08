package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.camera.PreviewHintUiState
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun PreviewHintOverlay(
    state: PreviewHintUiState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        PreviewHintUiState.Idle -> Unit
        PreviewHintUiState.Requesting -> PreviewHintLoadingCard(modifier = modifier)
        is PreviewHintUiState.Success -> PreviewHintMessageCard(
            message = state.result.message,
            onDismiss = onDismiss,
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
                text = "Gợi ý AI",
                color = colors.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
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
            text = message,
            color = colors.textPrimary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(end = 8.dp),
        )
    }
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
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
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
