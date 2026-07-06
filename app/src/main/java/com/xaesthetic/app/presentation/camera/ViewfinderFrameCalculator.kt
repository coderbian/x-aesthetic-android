package com.xaesthetic.app.presentation.camera

data class ViewfinderFrame(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
)

/** Bias for 1:1 vertical placement: 0 = top, 0.5 = center; lower values shift preview upward. */
const val ONE_ONE_VERTICAL_BIAS = 0.35f

fun computeViewfinderFrame(
    aspectRatio: AspectRatio,
    screenWidthPx: Float,
    screenHeightPx: Float,
    topBarHeightPx: Float,
): ViewfinderFrame {
    require(screenWidthPx > 0f && screenHeightPx > 0f) {
        "Screen dimensions must be positive."
    }

    return when (aspectRatio) {
        AspectRatio.Full -> ViewfinderFrame(
            left = 0f,
            top = 0f,
            width = screenWidthPx,
            height = screenHeightPx,
        )
        AspectRatio.ThreeFour -> {
            val width = screenWidthPx
            val height = width * (4f / 3f)
            ViewfinderFrame(
                left = 0f,
                top = topBarHeightPx,
                width = width,
                height = height,
            )
        }
        AspectRatio.NineSixteen -> {
            val width = screenWidthPx
            val height = width * (16f / 9f)
            ViewfinderFrame(
                left = 0f,
                top = topBarHeightPx,
                width = width,
                height = height,
            )
        }
        AspectRatio.OneOne -> {
            val availableHeight = (screenHeightPx - topBarHeightPx).coerceAtLeast(0f)
            val size = minOf(screenWidthPx, availableHeight)
            val left = (screenWidthPx - size) / 2f
            val top = topBarHeightPx + (availableHeight - size) * ONE_ONE_VERTICAL_BIAS
            ViewfinderFrame(
                left = left,
                top = top,
                width = size,
                height = size,
            )
        }
    }
}
