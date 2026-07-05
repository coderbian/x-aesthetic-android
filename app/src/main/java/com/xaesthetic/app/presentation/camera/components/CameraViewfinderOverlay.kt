package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.xaesthetic.app.presentation.camera.CompositionGuide
import com.xaesthetic.app.presentation.camera.GuideToggles

@Composable
fun CameraViewfinderOverlay(
    guideToggles: GuideToggles,
    compositionGuide: CompositionGuide,
    modifier: Modifier = Modifier,
) {
    val gridColor = Color.White.copy(alpha = 0.2f)
    val guideColor = Color.White.copy(alpha = 0.35f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        if (guideToggles.showCompositionGuide) {
            when (compositionGuide) {
                CompositionGuide.RuleOfThirds -> {
                    drawGrid(gridColor, width, height, columns = 3, rows = 3)
                }
                CompositionGuide.GoldenRatio -> {
                    drawGrid(gridColor, width, height, columns = 3, rows = 3)
                    val phi = 0.618f
                    drawLine(guideColor, Offset(width * phi, 0f), Offset(width * phi, height), 1.5f)
                    drawLine(guideColor, Offset(width * (1 - phi), 0f), Offset(width * (1 - phi), height), 1.5f)
                }
                CompositionGuide.GoldenTriangle -> {
                    val path = Path().apply {
                        moveTo(width / 2f, height * 0.08f)
                        lineTo(width * 0.92f, height * 0.92f)
                        lineTo(width * 0.08f, height * 0.92f)
                        close()
                    }
                    drawPath(path, guideColor, style = Stroke(width = 1.5f))
                }
                CompositionGuide.LShape -> {
                    drawLine(guideColor, Offset(width * 0.12f, height * 0.2f), Offset(width * 0.12f, height * 0.8f), 1.5f)
                    drawLine(guideColor, Offset(width * 0.12f, height * 0.8f), Offset(width * 0.7f, height * 0.8f), 1.5f)
                }
                CompositionGuide.Diagonal -> {
                    drawLine(guideColor, Offset(0f, height), Offset(width, 0f), 1.5f)
                }
                CompositionGuide.Centered -> {
                    drawLine(guideColor, Offset(width / 2f, 0f), Offset(width / 2f, height), 1.5f)
                    drawLine(guideColor, Offset(0f, height / 2f), Offset(width, height / 2f), 1.5f)
                }
                CompositionGuide.LeadingLines -> {
                    drawLine(guideColor, Offset(width * 0.2f, height), Offset(width / 2f, height * 0.35f), 1.5f)
                    drawLine(guideColor, Offset(width * 0.8f, height), Offset(width / 2f, height * 0.35f), 1.5f)
                }
            }
        }

        if (guideToggles.showHorizon) {
            drawLine(
                color = guideColor,
                start = Offset(0f, height * 0.55f),
                end = Offset(width, height * 0.55f),
                strokeWidth = 1.5f,
            )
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
