package com.xaesthetic.app.presentation.camera

import androidx.compose.ui.geometry.Offset
import kotlin.math.min
import kotlin.math.sqrt

data class GuideContentRect(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
) {
    val centerX: Float get() = left + width / 2f
    val centerY: Float get() = top + height / 2f
}

data class TriangleVertices(
    val baseLeft: Offset,
    val baseRight: Offset,
    val apex: Offset,
)

data class LShapeVertices(
    val verticalTop: Offset,
    val corner: Offset,
    val horizontalEnd: Offset,
)

const val GUIDE_CONTENT_INSET_RATIO = 0.1f
const val TRIANGLE_CONTENT_INSET_RATIO = 0f
const val L_SHAPE_CONTENT_INSET_RATIO = 0.02f
private const val GOLDEN_TRIANGLE_BASE_WIDTH_RATIO = 0.99f
private const val GOLDEN_TRIANGLE_HEIGHT_FILL_RATIO = 0.99f
private const val L_SHAPE_ARM_RATIO = 0.98f
const val L_SHAPE_LONG_TO_SHORT_RATIO = 1.6f

fun guideContentRect(
    frameWidth: Float,
    frameHeight: Float,
    insetRatio: Float = GUIDE_CONTENT_INSET_RATIO,
): GuideContentRect {
    val insetX = frameWidth * insetRatio
    val insetY = frameHeight * insetRatio
    return GuideContentRect(
        left = insetX,
        top = insetY,
        width = (frameWidth - insetX * 2f).coerceAtLeast(0f),
        height = (frameHeight - insetY * 2f).coerceAtLeast(0f),
    )
}

fun centeredEquilateralTriangle(frameWidth: Float, frameHeight: Float): TriangleVertices {
    val content = guideContentRect(frameWidth, frameHeight, insetRatio = TRIANGLE_CONTENT_INSET_RATIO)
    val sqrt3 = sqrt(3f)
    val maxInscribedBase = min(content.width, content.height / sqrt3)
    val baseWidth = min(
        min(
            content.width * GOLDEN_TRIANGLE_BASE_WIDTH_RATIO,
            content.height / sqrt3 * GOLDEN_TRIANGLE_HEIGHT_FILL_RATIO,
        ),
        maxInscribedBase,
    )
    val triangleHeight = baseWidth * sqrt3 / 2f
    val baseY = content.centerY + triangleHeight / 2f
    val apexY = baseY - triangleHeight
    val halfBase = baseWidth / 2f
    return TriangleVertices(
        baseLeft = Offset(content.centerX - halfBase, baseY),
        baseRight = Offset(content.centerX + halfBase, baseY),
        apex = Offset(content.centerX, apexY),
    )
}

fun centeredLShape(frameWidth: Float, frameHeight: Float): LShapeVertices {
    val content = guideContentRect(frameWidth, frameHeight, insetRatio = L_SHAPE_CONTENT_INSET_RATIO)
    val shortArm = min(
        content.width * L_SHAPE_ARM_RATIO,
        content.height * L_SHAPE_ARM_RATIO / L_SHAPE_LONG_TO_SHORT_RATIO,
    )
    val longArm = shortArm * L_SHAPE_LONG_TO_SHORT_RATIO
    val left = content.left + (content.width - shortArm) / 2f
    val top = content.top + (content.height - longArm) / 2f
    val corner = Offset(left, top + longArm)
    return LShapeVertices(
        verticalTop = Offset(left, top),
        corner = corner,
        horizontalEnd = Offset(left + shortArm, corner.y),
    )
}
