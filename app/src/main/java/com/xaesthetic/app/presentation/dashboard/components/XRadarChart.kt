package com.xaesthetic.app.presentation.dashboard.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.design.xSurfaceColors
import java.util.Locale

@Composable
fun XRadarChart(
    overallScore: Float,
    lightingScore: Float,
    compositionScore: Float,
    subjectScore: Float,
    backgroundScore: Float,
    modifier: Modifier = Modifier,
) {
    val colors = xSurfaceColors
    val borderAlphaColor = colors.border.copy(alpha = 0.5f)
    val primaryColor = colors.primary
    val primarySoftColor = colors.primary.copy(alpha = 0.2f)

    Box(
        modifier = modifier.size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer axis labels using layout alignment
        Text(
            text = "ÁNH SÁNG",
            color = colors.textSecondary,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        Text(
            text = "BỐ CỤC",
            color = colors.textSecondary,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterEnd)
        )
        Text(
            text = "CHỦ THỂ",
            color = colors.textSecondary,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
        Text(
            text = "HẬU CẢNH",
            color = colors.textSecondary,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterStart)
        )

        // Center labels
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = String.format(Locale.US, "%.1f", overallScore),
                color = colors.primary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "TỔNG QUÁT",
                color = colors.textMuted,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
        }

        // Radar chart drawn inside
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val width = size.width
            val height = size.height
            val centerX = width / 2
            val centerY = height / 2

            // Leave space for the outer text labels (approx. 24.dp / 48px padding)
            val padding = 24.dp.toPx()
            val maxRadius = (minOf(width, height) / 2) - padding

            // 1. Draw concentric grid polygons (4 levels: 25%, 50%, 75%, 100%)
            val levels = listOf(0.25f, 0.50f, 0.75f, 1.00f)
            levels.forEach { level ->
                val radius = maxRadius * level
                val path = Path().apply {
                    moveTo(centerX, centerY - radius) // Top
                    lineTo(centerX + radius, centerY) // Right
                    lineTo(centerX, centerY + radius) // Bottom
                    lineTo(centerX - radius, centerY) // Left
                    close()
                }
                drawPath(
                    path = path,
                    color = borderAlphaColor,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // 2. Draw axis lines
            // Vertical axis line
            drawLine(
                color = borderAlphaColor,
                start = Offset(centerX, centerY - maxRadius),
                end = Offset(centerX, centerY + maxRadius),
                strokeWidth = 1.dp.toPx()
            )
            // Horizontal axis line
            drawLine(
                color = borderAlphaColor,
                start = Offset(centerX - maxRadius, centerY),
                end = Offset(centerX + maxRadius, centerY),
                strokeWidth = 1.dp.toPx()
            )

            // 3. Draw filled data polygon
            // Lighting -> Top
            // Composition -> Right
            // Subject -> Bottom
            // Background -> Left
            // Ensure values are clamped to [0f, 1f]
            val lVal = lightingScore.coerceIn(0f, 1f)
            val cVal = compositionScore.coerceIn(0f, 1f)
            val sVal = subjectScore.coerceIn(0f, 1f)
            val bVal = backgroundScore.coerceIn(0f, 1f)

            val pTop = Offset(centerX, centerY - lVal * maxRadius)
            val pRight = Offset(centerX + cVal * maxRadius, centerY)
            val pBottom = Offset(centerX, centerY + sVal * maxRadius)
            val pLeft = Offset(centerX - bVal * maxRadius, centerY)

            val dataPath = Path().apply {
                moveTo(pTop.x, pTop.y)
                lineTo(pRight.x, pRight.y)
                lineTo(pBottom.x, pBottom.y)
                lineTo(pLeft.x, pLeft.y)
                close()
            }

            // Fill shape
            drawPath(
                path = dataPath,
                color = primarySoftColor
            )

            // Draw border stroke
            drawPath(
                path = dataPath,
                color = primaryColor,
                style = Stroke(width = 2.dp.toPx())
            )

            // 4. Draw circles at vertices
            drawCircle(color = primaryColor, radius = 3.dp.toPx(), center = pTop)
            drawCircle(color = primaryColor, radius = 3.dp.toPx(), center = pRight)
            drawCircle(color = primaryColor, radius = 3.dp.toPx(), center = pBottom)
            drawCircle(color = primaryColor, radius = 3.dp.toPx(), center = pLeft)
        }
    }
}
