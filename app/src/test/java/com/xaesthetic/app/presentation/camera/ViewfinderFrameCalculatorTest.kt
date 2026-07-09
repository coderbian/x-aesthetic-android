package com.xaesthetic.app.presentation.camera

import org.junit.Assert.assertEquals
import org.junit.Test

class ViewfinderFrameCalculatorTest {
    private val screenWidth          = 1080f
    private val screenHeight         = 2400f
    private val topBarHeight         = 120f
    private val bottomBarHeight      = 500f   // zoom row + shutter + nav bar  → zoomRowTop = 1900
    private val bottomControlsHeight = 280f   // CameraBottomControls height (unused in 9:16 formula when modeSelectorTopY > 0)
    // Absolute Y of AUTO/PROFESSIONAL row = cạnh dưới hàng shutter button
    private val modeSelectorTopY     = 2150f  // positionInWindow().y of ModeSelector

    // zoomRowTop       = 2400 - 500 = 1900
    // emptySpaceHeight = 1900 - 120 = 1780

    @Test
    fun oneOne_centersInZone() {
        // emptySpace = 1780; height = 1080 → top = 120 + (1780-1080)/2 = 470
        val frame = computeViewfinderFrame(
            aspectRatio            = AspectRatio.OneOne,
            screenWidthPx          = screenWidth,
            screenHeightPx         = screenHeight,
            topBarHeightPx         = topBarHeight,
            bottomBarHeightPx      = bottomBarHeight,
            bottomControlsHeightPx = bottomControlsHeight,
            modeSelectorHeightPx   = modeSelectorTopY,
        )

        val zoomRowTop  = screenHeight - bottomBarHeight
        val emptySpace  = zoomRowTop - topBarHeight
        val expectedTop = topBarHeight + (emptySpace - screenWidth) / 2f  // 470

        assertEquals(screenWidth, frame.width)
        assertEquals(screenWidth, frame.height)
        assertEquals(0f, frame.left)
        assertEquals(expectedTop, frame.top)
    }

    @Test
    fun threeFour_centersInZone() {
        // height = 1440; top = 120 + (1780-1440)/2 = 290
        val frame = computeViewfinderFrame(
            aspectRatio            = AspectRatio.ThreeFour,
            screenWidthPx          = screenWidth,
            screenHeightPx         = screenHeight,
            topBarHeightPx         = topBarHeight,
            bottomBarHeightPx      = bottomBarHeight,
            bottomControlsHeightPx = bottomControlsHeight,
            modeSelectorHeightPx   = modeSelectorTopY,
        )

        val zoomRowTop     = screenHeight - bottomBarHeight
        val emptySpace     = zoomRowTop - topBarHeight
        val expectedHeight = screenWidth * (4f / 3f)
        val expectedTop    = topBarHeight + (emptySpace - expectedHeight) / 2f  // 290

        assertEquals(0f, frame.left)
        assertEquals(expectedTop, frame.top)
        assertEquals(screenWidth, frame.width)
        assertEquals(expectedHeight, frame.height)
    }

    @Test
    fun nineSixteen_bottomPinnedToModeSelectorTopY() {
        // shutterBottom = modeSelectorTopY = 2150; height = 1920 → top = 230
        val frame = computeViewfinderFrame(
            aspectRatio            = AspectRatio.NineSixteen,
            screenWidthPx          = screenWidth,
            screenHeightPx         = screenHeight,
            topBarHeightPx         = topBarHeight,
            bottomBarHeightPx      = bottomBarHeight,
            bottomControlsHeightPx = bottomControlsHeight,
            modeSelectorHeightPx   = modeSelectorTopY,
        )

        val expectedHeight = screenWidth * (16f / 9f)           // 1920
        val expectedTop    = (modeSelectorTopY - expectedHeight).coerceAtLeast(0f) // 230

        assertEquals(0f, frame.left)
        assertEquals(expectedTop, frame.top)
        assertEquals(screenWidth, frame.width)
        assertEquals(expectedHeight, frame.height)
    }

    @Test
    fun full_fillsEntireScreen() {
        val frame = computeViewfinderFrame(
            aspectRatio            = AspectRatio.Full,
            screenWidthPx          = screenWidth,
            screenHeightPx         = screenHeight,
            topBarHeightPx         = topBarHeight,
            bottomBarHeightPx      = bottomBarHeight,
            bottomControlsHeightPx = bottomControlsHeight,
            modeSelectorHeightPx   = modeSelectorTopY,
        )

        assertEquals(0f, frame.left)
        assertEquals(0f, frame.top)
        assertEquals(screenWidth, frame.width)
        assertEquals(screenHeight, frame.height)
    }
}
