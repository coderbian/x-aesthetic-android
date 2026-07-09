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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.xaesthetic.app.presentation.camera.CompositionGuide
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.cameraColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val CompositionGuideStrokeWidthPx = 1.5f
private const val HorizonStrokeWidthPx = 3f

@Composable
fun CameraViewfinderOverlay(
    compositionGuide: CompositionGuide?,
    horizonEnabled: Boolean,
    horizonAngleDegrees: Float,
    modifier: Modifier = Modifier,
) {
    val guideColor = Color.White.copy(alpha = 0.55f)
    val colors = cameraColors

    Box(modifier = modifier.fillMaxSize()) {
        if (compositionGuide != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                when (compositionGuide) {
                    CompositionGuide.RuleOfThirds    -> drawRuleOfThirds(guideColor, width, height)
                    CompositionGuide.Centered        -> drawCenterCross(guideColor, width, height)
                    CompositionGuide.GoldenSpiral    -> drawGoldenSpiral(guideColor, width, height)
                    CompositionGuide.Diagonal        -> drawDiagonal(guideColor, width, height)
                    CompositionGuide.Triangle        -> drawTriangle(guideColor, width, height)
                    CompositionGuide.SCurve          -> drawSCurve(guideColor, width, height)
                    CompositionGuide.LShape          -> drawLShape(guideColor, width, height)
                    CompositionGuide.Radial          -> drawRadial(guideColor, width, height)
                    CompositionGuide.Tunnel          -> drawTunnel(guideColor, width, height)
                    CompositionGuide.GoldenTriangle  -> drawGoldenTriangle(guideColor, width, height)
                    CompositionGuide.Circle          -> drawCircle(guideColor, width, height)
                    CompositionGuide.GoldenRectangle -> drawGoldenRectangle(guideColor, width, height)
                }
            }
        }

        if (horizonEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val angle = Math.toRadians(horizonAngleDegrees.toDouble())
                val center = Offset(size.width / 2f, size.height / 2f)
                val dx = cos(angle).toFloat() * size.width / 2f
                val dy = sin(angle).toFloat() * size.width / 2f
                drawLine(
                    color = colors.primary.copy(alpha = 0.55f),
                    start = Offset(center.x - dx, center.y - dy),
                    end = Offset(center.x + dx, center.y + dy),
                    strokeWidth = HorizonStrokeWidthPx,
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

// ──────────────────────────────────────────────────────────────
// 1. Rule of Thirds — lưới 3×3
// ──────────────────────────────────────────────────────────────
private fun DrawScope.drawRuleOfThirds(color: Color, w: Float, h: Float) {
    val stroke = CompositionGuideStrokeWidthPx
    for (col in 1..2) {
        val x = w * col / 3f
        drawLine(color, Offset(x, 0f), Offset(x, h), stroke)
    }
    for (row in 1..2) {
        val y = h * row / 3f
        drawLine(color, Offset(0f, y), Offset(w, y), stroke)
    }
    // Intersection dots
    val dotR = 6f
    for (col in 1..2) for (row in 1..2) {
        drawCircle(color, dotR, Offset(w * col / 3f, h * row / 3f))
    }
}

// ──────────────────────────────────────────────────────────────
// 2. Center cross — chữ thập trung tâm
// ──────────────────────────────────────────────────────────────
private fun DrawScope.drawCenterCross(color: Color, w: Float, h: Float) {
    val stroke = CompositionGuideStrokeWidthPx
    drawLine(color, Offset(w / 2f, 0f), Offset(w / 2f, h), stroke)
    drawLine(color, Offset(0f, h / 2f), Offset(w, h / 2f), stroke)
}

// ──────────────────────────────────────────────────────────────
// 3. Golden Spiral — đường xoáy tỷ lệ vàng (Fibonacci)
// ──────────────────────────────────────────────────────────────
private fun DrawScope.drawGoldenSpiral(color: Color, w: Float, h: Float) {
    val phi = 1.618034f
    val stroke = Stroke(width = CompositionGuideStrokeWidthPx * 1.5f)

    // Draw spiral approximated with Fibonacci rectangles & quarter-circle arcs
    // The spiral starts from bottom-right and winds counter-clockwise (standard orientation)
    // We fit the largest Fibonacci rectangle into the frame
    val path = Path()

    // Determine the Fibonacci rectangle grid
    // a1 = w, a0 = w/phi; h must equal a1+a0 = w + w/phi = w*(1+1/phi)=w*phi
    // Scale so that w*(phi+1)/phi == h, i.e. use the given frame as the container

    // Map the spiral to the full frame: anchor top-left at (0,0)
    // Rectangle sequence (each is 1/phi of the previous in one dimension):
    // R1: full frame (w × h)  — arc center at bottom-right corner
    // R2: w/phi × h (left portion) — arc center at bottom-left of R2
    // etc.
    // Simplified: draw the spiral scaled to the frame dimensions

    val r1w = w
    val r1h = h
    val r1x = 0f
    val r1y = 0f

    // R2 is a square of side r1h placed on the right
    val r2s = r1h          // square side = height
    val r2x = r1w - r2s
    val r2y = r1y

    // R3 is a square placed above R2
    val r3s = r2s / phi
    val r3x = r2x
    val r3y = r2y + r2s - r3s

    // R4 is a square placed to the right of R3
    val r4s = r3s / phi
    val r4x = r3x + r3s - r4s
    val r4y = r3y

    // R5
    val r5s = r4s / phi
    val r5x = r4x
    val r5y = r4y + r5s - r5s

    // Draw arcs for each rectangle
    // Arc 1: in R2 (the big square), quarter circle, center = top-right of R2
    path.arcTo(
        rect = Rect(Offset(r2x - r2s, r2y), Size(r2s * 2f, r2s * 2f)),
        startAngleDegrees = 0f,
        sweepAngleDegrees = -90f,
        forceMoveTo = true,
    )
    // Arc 2: in R3
    path.arcTo(
        rect = Rect(Offset(r3x, r3y - r3s), Size(r3s * 2f, r3s * 2f)),
        startAngleDegrees = -90f,
        sweepAngleDegrees = -90f,
        forceMoveTo = false,
    )
    // Arc 3: in R4
    path.arcTo(
        rect = Rect(Offset(r4x - r4s, r4y), Size(r4s * 2f, r4s * 2f)),
        startAngleDegrees = 180f,
        sweepAngleDegrees = -90f,
        forceMoveTo = false,
    )
    // Arc 4: in R5
    path.arcTo(
        rect = Rect(Offset(r5x, r5y), Size(r5s * 2f, r5s * 2f)),
        startAngleDegrees = 90f,
        sweepAngleDegrees = -90f,
        forceMoveTo = false,
    )

    drawPath(path, color, style = stroke)
}

// ──────────────────────────────────────────────────────────────
// 4. Diagonal — 2 đường chéo góc
// ──────────────────────────────────────────────────────────────
private fun DrawScope.drawDiagonal(color: Color, w: Float, h: Float) {
    val stroke = CompositionGuideStrokeWidthPx
    drawLine(color, Offset(0f, 0f), Offset(w, h), stroke)
    drawLine(color, Offset(w, 0f), Offset(0f, h), stroke)
}

// ──────────────────────────────────────────────────────────────
// 5. Triangle — đường kim tự tháp (tam giác cân)
// ──────────────────────────────────────────────────────────────
private fun DrawScope.drawTriangle(color: Color, w: Float, h: Float) {
    val stroke = CompositionGuideStrokeWidthPx
    val inset = w * 0.04f
    val apex   = Offset(w / 2f, h * 0.08f)
    val baseL  = Offset(inset, h * 0.92f)
    val baseR  = Offset(w - inset, h * 0.92f)
    drawLine(color, apex, baseL, stroke)
    drawLine(color, apex, baseR, stroke)
    drawLine(color, baseL, baseR, stroke)
}

// ──────────────────────────────────────────────────────────────
// 6. S-Curve — đường chữ S
// ──────────────────────────────────────────────────────────────
private fun DrawScope.drawSCurve(color: Color, w: Float, h: Float) {
    val path = Path()
    // S drawn from bottom-center curving through mid-frame to top-center
    path.moveTo(w * 0.5f, h)
    path.cubicTo(
        w * 0.1f, h * 0.75f,
        w * 0.9f, h * 0.5f,
        w * 0.5f, h * 0.25f,
    )
    path.cubicTo(
        w * 0.1f, h * 0.0f,
        w * 0.0f, h * 0.0f,
        w * 0.5f, 0f,
    )
    drawPath(path, color, style = Stroke(width = CompositionGuideStrokeWidthPx * 1.5f))
}

// ──────────────────────────────────────────────────────────────
// 7. L-Shape — đường chữ L (góc dưới-trái)
// ──────────────────────────────────────────────────────────────
private fun DrawScope.drawLShape(color: Color, w: Float, h: Float) {
    val stroke = CompositionGuideStrokeWidthPx
    val padX = w * 0.2f
    val padY = h * 0.15f
    // Vertical arm (left side, full height minus padding)
    val corner = Offset(padX, h - padY)
    val topV   = Offset(padX, padY)
    val endH   = Offset(w - padX, h - padY)
    drawLine(color, topV, corner, stroke)
    drawLine(color, corner, endH, stroke)
}

// ──────────────────────────────────────────────────────────────
// 8. Radial — đường tỏa (vanishing point rays)
// ──────────────────────────────────────────────────────────────
private fun DrawScope.drawRadial(color: Color, w: Float, h: Float) {
    val stroke = CompositionGuideStrokeWidthPx
    val cx = w / 2f
    val cy = h / 2f
    val numRays = 16
    val corners = listOf(
        Offset(0f, 0f), Offset(w, 0f),
        Offset(w, h), Offset(0f, h),
        Offset(w / 2f, 0f), Offset(w / 2f, h),
        Offset(0f, h / 2f), Offset(w, h / 2f),
        Offset(w * 0.25f, 0f), Offset(w * 0.75f, 0f),
        Offset(w * 0.25f, h), Offset(w * 0.75f, h),
        Offset(0f, h * 0.25f), Offset(0f, h * 0.75f),
        Offset(w, h * 0.25f), Offset(w, h * 0.75f),
    )
    for (i in 0 until numRays) {
        drawLine(color, Offset(cx, cy), corners[i], stroke)
    }
}

// ──────────────────────────────────────────────────────────────
// 9. Tunnel — đường hầm (frame in frame, converging rectangles)
// ──────────────────────────────────────────────────────────────
private fun DrawScope.drawTunnel(color: Color, w: Float, h: Float) {
    val stroke = CompositionGuideStrokeWidthPx
    val levels = 3
    for (i in 1..levels) {
        val factor = i.toFloat() / (levels + 1f)
        val left   = w * factor * 0.5f
        val top    = h * factor * 0.5f
        val right  = w - left
        val bottom = h - top
        drawLine(color, Offset(left, top), Offset(right, top), stroke)
        drawLine(color, Offset(right, top), Offset(right, bottom), stroke)
        drawLine(color, Offset(right, bottom), Offset(left, bottom), stroke)
        drawLine(color, Offset(left, bottom), Offset(left, top), stroke)
        // Diagonal lines connecting corners to outer corners
        if (i == 1) {
            drawLine(color, Offset(0f, 0f), Offset(left, top), stroke)
            drawLine(color, Offset(w, 0f), Offset(right, top), stroke)
            drawLine(color, Offset(w, h), Offset(right, bottom), stroke)
            drawLine(color, Offset(0f, h), Offset(left, bottom), stroke)
        }
    }
}

// ──────────────────────────────────────────────────────────────
// 10. Golden Triangle — tam giác tỷ lệ vàng
//     Đường chéo chính + 2 đường vuông góc từ 2 góc còn lại
// ──────────────────────────────────────────────────────────────
private fun DrawScope.drawGoldenTriangle(color: Color, w: Float, h: Float) {
    val stroke = CompositionGuideStrokeWidthPx
    // Primary diagonal: bottom-left → top-right
    drawLine(color, Offset(0f, h), Offset(w, 0f), stroke)
    // Foot of perpendicular from top-left (0,0) onto the diagonal
    val denom = w * w + h * h
    if (denom > 0f) {
        val xI = w * h * h / denom
        val yI = w * w * h / denom
        drawLine(color, Offset(0f, 0f), Offset(xI, yI), stroke)
        // Foot of perpendicular from bottom-right (w,h) onto the diagonal
        drawLine(color, Offset(w, h), Offset(w - xI, h - yI), stroke)
    }
    // Also draw the secondary diagonal for the full X look
    drawLine(color, Offset(0f, 0f), Offset(w, h), stroke)
}

// ──────────────────────────────────────────────────────────────
// 11. Circle — đường tròn (inscribed circle)
// ──────────────────────────────────────────────────────────────
private fun DrawScope.drawCircle(color: Color, w: Float, h: Float) {
    val radius = minOf(w, h) * 0.42f
    val cx = w / 2f
    val cy = h / 2f
    drawCircle(
        color = color,
        radius = radius,
        center = Offset(cx, cy),
        style = Stroke(width = CompositionGuideStrokeWidthPx * 1.5f),
    )
}

// ──────────────────────────────────────────────────────────────
// 12. Golden Rectangle — chữ nhật tỷ lệ vàng
//     Chia frame thành hình vuông + hình chữ nhật tỷ lệ vàng,
//     lặp lại vài lần (giống bố cục Fibonacci rectangle)
// ──────────────────────────────────────────────────────────────
private fun DrawScope.drawGoldenRectangle(color: Color, w: Float, h: Float) {
    val stroke = CompositionGuideStrokeWidthPx
    val phi = 1.618034f
    // Use 3 levels of subdivision
    // Level 1: vertical split — square on right (side = h), rectangle on left
    val sq1 = h  // square side
    val div1x = w - sq1
    if (div1x > 0f) {
        drawLine(color, Offset(div1x, 0f), Offset(div1x, h), stroke)
        // Level 2: inside right square, horizontal split — square on bottom
        val sq2 = sq1 / phi
        val div2y = sq1 - sq2
        drawLine(color, Offset(div1x, div2y), Offset(w, div2y), stroke)
        // Level 3: inside that smaller rectangle, vertical split
        val sq3 = sq2 / phi
        val div3x = div1x + sq3
        drawLine(color, Offset(div3x, div2y), Offset(div3x, sq1), stroke)
    }
    // Also draw the two golden ratio lines (same as old GoldenRatio grid)
    val phi2 = 0.618f
    drawLine(color, Offset(w * phi2, 0f), Offset(w * phi2, h), stroke)
    drawLine(color, Offset(0f, h * phi2), Offset(w, h * phi2), stroke)
}

private fun DrawScope.drawGrid(
    color: Color,
    width: Float,
    height: Float,
    columns: Int,
    rows: Int,
) {
    for (column in 1 until columns) {
        val x = width * column / columns
        drawLine(color, Offset(x, 0f), Offset(x, height), CompositionGuideStrokeWidthPx)
    }
    for (row in 1 until rows) {
        val y = height * row / rows
        drawLine(color, Offset(0f, y), Offset(width, y), CompositionGuideStrokeWidthPx)
    }
}
