package com.xaesthetic.app.presentation.camera

data class ViewfinderFrame(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
)

fun computeViewfinderFrame(
    aspectRatio: AspectRatio,
    screenWidthPx: Float,
    screenHeightPx: Float,
    topBarHeightPx: Float,
    bottomBarHeightPx: Float = 0f,
    bottomControlsHeightPx: Float = 0f,
    // Tọa độ Y tuyệt đối (positionInWindow().y) của hàng AUTO/PROFESSIONAL.
    // Đây chính là cạnh dưới hàng shutter = mốc đáy cho preview 9:16.
    modeSelectorHeightPx: Float = 0f,
): ViewfinderFrame {
    require(screenWidthPx > 0f && screenHeightPx > 0f) {
        "Screen dimensions must be positive."
    }

    val topBar     = if (topBarHeightPx    > 0f) topBarHeightPx    else 150f
    // bottomBar = zoom row + shutter area + nav bar → đỉnh hàng zoom
    val bottomBar  = if (bottomBarHeightPx > 0f) bottomBarHeightPx else 500f

    // Vùng trống giữa đáy top bar và đỉnh hàng zoom (dùng cho 1:1, 3:4)
    val zoomRowTop       = screenHeightPx - bottomBar
    val emptySpaceHeight = (zoomRowTop - topBar).coerceAtLeast(0f)

    // Mốc đáy cho 9:16: tọa độ Y tuyệt đối của đỉnh hàng AUTO/PROFESSIONAL
    // = cạnh dưới hàng shutter button.
    // Fallback nếu chưa đo được: dùng shutterRowTop cũ (screenHeight - bottomControls).
    val bottomControls   = if (bottomControlsHeightPx > 0f) bottomControlsHeightPx else 350f
    val shutterBottom    = if (modeSelectorHeightPx   > 0f) modeSelectorHeightPx
                          else (screenHeightPx - bottomControls)

    return when (aspectRatio) {
        AspectRatio.Full -> ViewfinderFrame(
            left = 0f, top = 0f,
            width = screenWidthPx, height = screenHeightPx,
        )

        AspectRatio.OneOne, AspectRatio.ThreeFour -> {
            val ratioMultiplier = if (aspectRatio == AspectRatio.OneOne) 1f else 4f / 3f
            val width  = screenWidthPx
            val height = width * ratioMultiplier
            // Căn giữa trong vùng trống [topBar, zoomRowTop]
            val top = topBar + (emptySpaceHeight - height) / 2f
            ViewfinderFrame(left = 0f, top = top.coerceAtLeast(0f), width = width, height = height)
        }

        AspectRatio.NineSixteen -> {
            val width  = screenWidthPx
            val height = width * (16f / 9f)
            // Đáy preview = cạnh dưới hàng shutter (= cạnh trên AUTO/PROFESSIONAL)
            // Preview kéo từ đó lên trên
            val top = (shutterBottom - height).coerceAtLeast(0f)
            ViewfinderFrame(left = 0f, top = top, width = width, height = height)
        }
    }
}
