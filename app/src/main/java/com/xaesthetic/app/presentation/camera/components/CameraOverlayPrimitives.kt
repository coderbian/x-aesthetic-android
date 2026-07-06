package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.design.XAestheticShapes
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraModalScrim(
    onDismiss: () -> Unit,
    scrimAlpha: Float = 0.28f,
    scrimColor: Color = Color(0xFFC8C8C8),
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scrimColor.copy(alpha = scrimAlpha))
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

@Composable
fun CameraOverlayModal(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    scrimAlpha: Float = 0.28f,
    panelAlpha: Float = 0.62f,
    scrimColor: Color = Color(0xFFC8C8C8),
    content: @Composable () -> Unit,
) {
    val colors = cameraColors

    CameraModalScrim(
        onDismiss = onDismiss,
        scrimAlpha = scrimAlpha,
        scrimColor = scrimColor,
    ) {
        Surface(
            modifier = modifier.fillMaxWidth(0.88f),
            shape = XAestheticShapes.card,
            color = colors.surface.copy(alpha = panelAlpha),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.1f),
            ),
        ) {
            Box(modifier = Modifier.padding(XAestheticSpacing.spaceMd)) {
                content()
            }
        }
    }
}
