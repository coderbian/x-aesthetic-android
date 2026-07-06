package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
            null -> drawGridOff(tint, scale)
            CompositionGuide.RuleOfThirds -> drawSvgPath(
                "M8 3V21M16 3V21M3 8H21M3 16H21",
                tint,
                scale,
                strokeWidth = 1.5f,
            )
            CompositionGuide.GoldenRatio -> drawSvgPath(
                "M12 21C16.9706 21 21 16.9706 21 12M12 21C7.02944 21 3 16.9706 3 12C3 7.02944 7.02944 3 12 3C16.9706 3 21 7.02944 21 12M12 21V12M21 12H12M12 12V6M12 12H16.5",
                tint,
                scale,
                strokeWidth = 1.2f,
            )
            CompositionGuide.GoldenTriangle -> drawSvgPath(
                "M12 4L20 18H4L12 4Z",
                tint,
                scale,
                strokeWidth = 1.2f,
            )
            CompositionGuide.LShape -> drawSvgPath(
                "M6 4V18H20",
                tint,
                scale,
                strokeWidth = 1.5f,
            )
            CompositionGuide.Diagonal -> drawSvgPath(
                "M4 20L20 4",
                tint,
                scale,
                strokeWidth = 1.5f,
            )
            CompositionGuide.Centered -> drawSvgPath(
                "M12 8V16M8 12H16M12 3V5M12 19V21M3 12H5M19 12H21",
                tint,
                scale,
                strokeWidth = 1.5f,
            )
            CompositionGuide.LeadingLines -> drawSvgPath(
                "M4 20L11 12M20 20L13 12M12 12V4",
                tint,
                scale,
                strokeWidth = 1.5f,
            )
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
