package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser
import com.xaesthetic.app.presentation.camera.CompositionGuide

@Composable
fun CompositionGuideIcon(
    guide: CompositionGuide?,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val scale = size.minDimension / 24f
        when (guide) {
            null ->
                // Off — grid with slash
                drawGridOff(tint, scale)

            CompositionGuide.RuleOfThirds ->
                // 3×3 grid lines
                drawSvgPath("M8 3V21M16 3V21M3 8H21M3 16H21", tint, scale, 1.5f)

            CompositionGuide.GoldenSpiral ->
                // Spiral approximation
                drawSvgPath(
                    "M21 3C21 12.94 13.38 21 4 21M21 3C21 3 14 3 14 10C14 16 21 16 21 21M14 10C14 6 17 3 21 3",
                    tint, scale, 1.3f,
                )

            CompositionGuide.Diagonal ->
                // Two diagonal lines
                drawSvgPath("M3 21L21 3M3 3L21 21", tint, scale, 1.5f)

            CompositionGuide.Triangle ->
                // Pyramid / equilateral triangle
                drawSvgPath("M12 3L21 21H3L12 3Z", tint, scale, 1.5f)

            CompositionGuide.SCurve ->
                // S curve
                drawSvgPath(
                    "M12 21C7 21 3 17.5 3 13.5C3 10 7 9 12 9C17 9 21 8 21 4.5C21 2 18 0 15 0",
                    tint, scale, 1.4f,
                )

            CompositionGuide.LShape ->
                // L shape
                drawSvgPath("M6 4V18H20", tint, scale, 1.5f)

            CompositionGuide.Radial ->
                // Starburst / radial lines from center
                drawSvgPath(
                    "M12 12L3 3M12 12L21 3M12 12L3 21M12 12L21 21M12 12L12 2M12 12L12 22M12 12L2 12M12 12L22 12",
                    tint, scale, 1.2f,
                )

            CompositionGuide.Tunnel ->
                // Concentric rectangles (tunnel effect)
                drawSvgPath(
                    "M3 3H21V21H3V3ZM6 6H18V18H6V6ZM9 9H15V15H9V9Z" +
                        "M3 3L6 6M21 3L18 6M21 21L18 18M3 21L6 18",
                    tint, scale, 1.2f,
                )

            CompositionGuide.GoldenTriangle ->
                // X diagonals + two perpendiculars
                drawSvgPath("M3 21L21 3M3 3L21 21M3 3L11 12M21 21L13 12", tint, scale, 1.2f)

            CompositionGuide.Circle ->
                // Circle
                drawSvgPath("M12 2C12 2 20 7 20 12C20 17 12 22 12 22C12 22 4 17 4 12C4 7 12 2 12 2Z", tint, scale, 1.4f)

            CompositionGuide.GoldenRectangle ->
                // Golden rectangle subdivisions
                drawSvgPath("M3 3H21V21H3V3ZM15 3V21M15 9H21M15 9L3 21", tint, scale, 1.3f)

            CompositionGuide.Centered ->
                // Center cross
                drawSvgPath("M12 3V21M3 12H21", tint, scale, 1.5f)
        }
    }
}

private fun DrawScope.drawSvgPath(
    pathData: String,
    color: Color,
    scale: Float,
    strokeWidth: Float,
) {
    val path = PathParser().parsePathString(pathData).toPath()
    val matrix = androidx.compose.ui.graphics.Matrix()
    matrix.scale(scale, scale)
    path.transform(matrix)
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth * scale, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawGridOff(color: Color, scale: Float) {
    drawSvgPath(
        "M8 3V21M16 3V21M3 8H21M3 16H21",
        color,
        scale,
        strokeWidth = 1.5f,
    )
    drawLine(
        color = color,
        start = Offset(4f * scale, 20f * scale),
        end = Offset(20f * scale, 4f * scale),
        strokeWidth = 1.5f * scale,
        cap = StrokeCap.Round,
    )
}
