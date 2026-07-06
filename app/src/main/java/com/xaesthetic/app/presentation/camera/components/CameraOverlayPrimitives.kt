package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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

@Composable
fun CameraFloatingBar(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = cameraColors

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 52.dp, start = XAestheticSpacing.spaceMd, end = XAestheticSpacing.spaceMd),
        shape = XAestheticShapes.card,
        color = colors.surfaceTranslucent,
    ) {
        Box(modifier = Modifier.padding(XAestheticSpacing.spaceSm)) {
            content()
        }
    }
}

@Composable
fun CameraOverlayModal(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = cameraColors

    CameraModalScrim(onDismiss = onDismiss) {
        Surface(
            modifier = modifier.fillMaxWidth(0.88f),
            shape = XAestheticShapes.card,
            color = colors.surface,
        ) {
            Box(modifier = Modifier.padding(XAestheticSpacing.spaceMd)) {
                content()
            }
        }
    }
}
