package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraCountdownOverlay(
    remainingSeconds: Int?,
    modifier: Modifier = Modifier,
) {
    if (remainingSeconds == null) return

    val colors = cameraColors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background.copy(alpha = 0.35f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = remainingSeconds.toString(),
            color = colors.textPrimary,
            fontSize = 72.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.surfaceTranslucent)
                .padding(horizontal = 40.dp, vertical = 24.dp),
        )
    }
}
