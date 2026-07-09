package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.camera.FlashMode
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun FlashModeIcon(
    flashMode: FlashMode,
    modifier: Modifier = Modifier,
    iconSize: Dp = 24.dp,
    enabled: Boolean = true,
) {
    val colors = cameraColors
    val tint = if (!enabled) {
        colors.textDisabled
    } else {
        when (flashMode) {
            FlashMode.Off -> colors.textPrimary
            FlashMode.On -> colors.active
            FlashMode.Auto -> colors.textPrimary
        }
    }
    val imageVector = when (flashMode) {
        FlashMode.Off -> Icons.Default.FlashOff
        FlashMode.On, FlashMode.Auto -> Icons.Default.FlashOn
    }

    Box(modifier = modifier.size(iconSize)) {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
        if (flashMode == FlashMode.Auto) {
            Text(
                text = "A",
                color = if (enabled) colors.textPrimary else colors.textDisabled,
                fontSize = (iconSize.value * 0.34f).sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 1.dp, bottom = 1.dp),
            )
        }
    }
}

/** Yellow highlight applies only when flash is forced on, not in auto mode. */
fun FlashMode.showsActiveHighlight(): Boolean = this == FlashMode.On
