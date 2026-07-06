package com.xaesthetic.app.presentation.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ViewfinderFrameCalculatorTest {
    private val screenWidth = 1080f
    private val screenHeight = 2400f
    private val topBarHeight = 120f

    @Test
    fun threeFour_alignsBelowTopBarFullWidth() {
        val frame = computeViewfinderFrame(
            aspectRatio = AspectRatio.ThreeFour,
            screenWidthPx = screenWidth,
            screenHeightPx = screenHeight,
            topBarHeightPx = topBarHeight,
        )

        assertEquals(0f, frame.left)
        assertEquals(topBarHeight, frame.top)
        assertEquals(screenWidth, frame.width)
        assertEquals(screenWidth * (4f / 3f), frame.height)
    }

    @Test
    fun nineSixteen_isTallerThanThreeFour() {
        val threeFour = computeViewfinderFrame(
            aspectRatio = AspectRatio.ThreeFour,
            screenWidthPx = screenWidth,
            screenHeightPx = screenHeight,
            topBarHeightPx = topBarHeight,
        )
        val nineSixteen = computeViewfinderFrame(
            aspectRatio = AspectRatio.NineSixteen,
            screenWidthPx = screenWidth,
            screenHeightPx = screenHeight,
            topBarHeightPx = topBarHeight,
        )

        assertTrue(nineSixteen.height > threeFour.height)
        assertEquals(topBarHeight, nineSixteen.top)
        assertEquals(screenWidth, nineSixteen.width)
        assertEquals(screenWidth * (16f / 9f), nineSixteen.height)
    }

    @Test
    fun oneOne_isSquareAndBiasedUpward() {
        val frame = computeViewfinderFrame(
            aspectRatio = AspectRatio.OneOne,
            screenWidthPx = screenWidth,
            screenHeightPx = screenHeight,
            topBarHeightPx = topBarHeight,
        )

        val availableHeight = screenHeight - topBarHeight
        val expectedSize = minOf(screenWidth, availableHeight)
        val centeredTop = topBarHeight + (availableHeight - expectedSize) / 2f

        assertEquals(expectedSize, frame.width)
        assertEquals(expectedSize, frame.height)
        assertEquals((screenWidth - expectedSize) / 2f, frame.left)
        assertEquals(topBarHeight + (availableHeight - expectedSize) * ONE_ONE_VERTICAL_BIAS, frame.top)
        assertTrue(frame.top < centeredTop)
    }

    @Test
    fun full_fillsEntireScreen() {
        val frame = computeViewfinderFrame(
            aspectRatio = AspectRatio.Full,
            screenWidthPx = screenWidth,
            screenHeightPx = screenHeight,
            topBarHeightPx = topBarHeight,
        )

        assertEquals(0f, frame.left)
        assertEquals(0f, frame.top)
        assertEquals(screenWidth, frame.width)
        assertEquals(screenHeight, frame.height)
    }
}
