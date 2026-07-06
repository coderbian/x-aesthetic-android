package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.XAestheticTextStyle
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraViewfinderOverlay(
    gridEnabled: Boolean,
    aiCoachEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val gridColor = Color.White.copy(alpha = 0.2f)
    val colors = cameraColors

    Box(modifier = modifier.fillMaxSize()) {
        if (gridEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                drawGrid(gridColor, width, height, columns = 3, rows = 3)
            }
        }

        if (aiCoachEnabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 72.dp)
                    .background(colors.primary.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
                    .padding(horizontal = XAestheticSpacing.spaceMd, vertical = XAestheticSpacing.spaceXs),
            ) {
                Text(
                    text = "AI Coach",
                    style = XAestheticTextStyle.caption,
                    color = colors.primary,
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGrid(
    color: Color,
    width: Float,
    height: Float,
    columns: Int,
    rows: Int,
) {
    for (column in 1 until columns) {
        val x = width * column / columns
        drawLine(color, Offset(x, 0f), Offset(x, height), 1f)
    }
    for (row in 1 until rows) {
        val y = height * row / rows
        drawLine(color, Offset(0f, y), Offset(width, y), 1f)
    }
}
