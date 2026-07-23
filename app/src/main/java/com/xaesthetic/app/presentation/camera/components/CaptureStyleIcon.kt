package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.domain.CaptureStyle
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CaptureStyleIcon(
    style: CaptureStyle,
    tint: Color,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors

    Box(modifier = modifier) {
        Icon(
            imageVector = Icons.Default.Palette,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier
                .size(20.dp)
                .align(Alignment.Center),
        )
        if (!style.isNone) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(colors.surface),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = style.emoji,
                    fontSize = 9.sp,
                    lineHeight = 9.sp,
                )
            }
        }
    }
}
