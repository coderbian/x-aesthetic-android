package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.camera.CompositionGuide
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.cameraColors
import kotlin.math.min

@Composable
fun CameraViewfinderOverlay(
    compositionGuide: CompositionGuide?,
    horizonEnabled: Boolean,
    horizonAngleDegrees: Float,
    modifier: Modifier = Modifier,
) {
    val guideColor = Color.White.copy(alpha = 0.4f)
    val colors = cameraColors

    Box(modifier = modifier.fillMaxSize()) {
        if (compositionGuide != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                when (compositionGuide) {
                    CompositionGuide.RuleOfThirds -> drawRuleOfThirds(guideColor, width, height)
                    CompositionGuide.Centered -> drawCenterCross(guideColor, width, height)
                    CompositionGuide.GoldenRatio -> drawGoldenRatio(guideColor, width, height)
                    CompositionGuide.Diagonal -> drawDiagonal(guideColor, width, height)
                    CompositionGuide.GoldenTriangle -> drawGoldenTriangle(guideColor, width, height)
                    CompositionGuide.LShape -> drawLShape(guideColor, width, height)
                    CompositionGuide.LeadingLines -> drawLeadingLines(guideColor, width, height)
                }
            }
        }

        if (horizonEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val angle = Math.toRadians(horizonAngleDegrees.toDouble())
                val center = Offset(size.width / 2f, size.height / 2f)
                val dx = kotlin.math.cos(angle).toFloat() * size.width / 2f
                val dy = kotlin.math.sin(angle).toFloat() * size.width / 2f
                drawLine(
                    color = colors.primary.copy(alpha = 0.55f),
                    start = Offset(center.x - dx, center.y - dy),
                    end = Offset(center.x + dx, center.y + dy),
                    strokeWidth = 2f,
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(colors.surfaceSoft.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                    .padding(horizontal = XAestheticSpacing.spaceSm, vertical = XAestheticSpacing.spaceXs),
            ) {
                Icon(
                    imageVector = Icons.Default.Straighten,
                    contentDescription = "Horizon guide",
                    tint = colors.primary,
                )
            }
        }

    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRuleOfThirds(
    color: Color,
    width: Float,
    height: Float,
) {
    drawGrid(color, width, height, columns = 3, rows = 3)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCenterCross(
    color: Color,
    width: Float,
    height: Float,
) {
    drawLine(color, Offset(width / 2f, 0f), Offset(width / 2f, height), 1f)
    drawLine(color, Offset(0f, height / 2f), Offset(width, height / 2f), 1f)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGoldenRatio(
    color: Color,
    width: Float,
    height: Float,
) {
    val phi = 0.618f
    val vertical = width * phi
    val horizontal = height * phi
    drawLine(color, Offset(vertical, 0f), Offset(vertical, height), 1f)
    drawLine(color, Offset(width - vertical, 0f), Offset(width - vertical, height), 1f)
    drawLine(color, Offset(0f, horizontal), Offset(width, horizontal), 1f)
    drawLine(color, Offset(0f, height - horizontal), Offset(width, height - horizontal), 1f)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDiagonal(
    color: Color,
    width: Float,
    height: Float,
) {
    drawLine(color, Offset(0f, 0f), Offset(width, height), 1f)
    drawLine(color, Offset(width, 0f), Offset(0f, height), 1f)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGoldenTriangle(
    color: Color,
    width: Float,
    height: Float,
) {
    val path = Path().apply {
        moveTo(0f, height)
        lineTo(width, 0f)
        lineTo(width, height)
        close()
    }
    drawPath(path, color, style = Stroke(width = 1f))
    drawLine(color, Offset(width * 0.5f, height * 0.5f), Offset(width, 0f), 1f)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLShape(
    color: Color,
    width: Float,
    height: Float,
) {
    val arm = min(width, height) * 0.35f
    drawLine(color, Offset(0f, height - arm), Offset(0f, height), 1f)
    drawLine(color, Offset(0f, height), Offset(arm, height), 1f)
    drawLine(color, Offset(width - arm, 0f), Offset(width, 0f), 1f)
    drawLine(color, Offset(width, 0f), Offset(width, arm), 1f)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLeadingLines(
    color: Color,
    width: Float,
    height: Float,
) {
    drawLine(color, Offset(width * 0.2f, height), Offset(width * 0.55f, height * 0.35f), 1f)
    drawLine(color, Offset(width * 0.8f, height), Offset(width * 0.45f, height * 0.35f), 1f)
    drawLine(color, Offset(width * 0.35f, height * 0.65f), Offset(width * 0.65f, height * 0.65f), 1f)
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
