package com.xaesthetic.app.presentation.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CompositionGuideGeometryTest {
    @Test
    fun centeredEquilateralTriangle_isHorizontallyCentered() {
        val frameWidth = 1080f
        val frameHeight = 1440f
        val content = guideContentRect(frameWidth, frameHeight, insetRatio = TRIANGLE_CONTENT_INSET_RATIO)
        val triangle = centeredEquilateralTriangle(frameWidth, frameHeight)

        assertEquals(content.centerX, triangle.apex.x, 0.01f)
        assertEquals(triangle.apex.x, (triangle.baseLeft.x + triangle.baseRight.x) / 2f, 0.01f)
    }

    @Test
    fun centeredEquilateralTriangle_staysInsideContentRect() {
        val frameWidth = 1080f
        val frameHeight = 1920f
        val content = guideContentRect(frameWidth, frameHeight, insetRatio = TRIANGLE_CONTENT_INSET_RATIO)
        val triangle = centeredEquilateralTriangle(frameWidth, frameHeight)

        assertTrue(triangle.baseLeft.x >= content.left - 1f)
        assertTrue(triangle.baseRight.x <= content.left + content.width + 1f)
        assertTrue(triangle.apex.y >= content.top - 1f)
        assertTrue(triangle.baseLeft.y <= content.top + content.height + 1f)
    }

    @Test
    fun centeredLShape_isCenteredWithVerticalLongArm() {
        val frameWidth = 1080f
        val frameHeight = 1440f
        val content = guideContentRect(frameWidth, frameHeight, insetRatio = L_SHAPE_CONTENT_INSET_RATIO)
        val lShape = centeredLShape(frameWidth, frameHeight)

        val shortArm = lShape.horizontalEnd.x - lShape.corner.x
        val longArm = lShape.corner.y - lShape.verticalTop.y
        assertEquals(L_SHAPE_LONG_TO_SHORT_RATIO, longArm / shortArm, 0.01f)

        val shapeCenterX = lShape.verticalTop.x + shortArm / 2f
        val shapeCenterY = lShape.verticalTop.y + longArm / 2f

        assertEquals(content.centerX, shapeCenterX, 0.01f)
        assertEquals(content.centerY, shapeCenterY, 0.01f)
    }

    @Test
    fun centeredLShape_usesMostOfPreviewHeight() {
        val frameHeight = 1440f
        val lShape = centeredLShape(frameWidth = 1080f, frameHeight = frameHeight)

        val longArm = lShape.corner.y - lShape.verticalTop.y
        assertTrue(longArm >= frameHeight * 0.88f)
    }
}
