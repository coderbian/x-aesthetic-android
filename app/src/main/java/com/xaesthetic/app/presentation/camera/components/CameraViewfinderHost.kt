package com.xaesthetic.app.presentation.camera.components

import android.graphics.Paint
import android.view.View
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.viewinterop.AndroidView
import com.xaesthetic.app.domain.CaptureStyle
import com.xaesthetic.app.presentation.camera.AspectRatio
import com.xaesthetic.app.presentation.camera.ViewfinderFrame
import com.xaesthetic.app.presentation.camera.computeViewfinderFrame
import com.xaesthetic.app.presentation.design.cameraColors
import com.xaesthetic.app.service.image.CaptureStyleProcessor
import kotlin.math.roundToInt

@Composable
fun CameraViewfinderHost(
    aspectRatio: AspectRatio,
    topBarHeightPx: Float,
    bottomBarHeightPx: Float,
    bottomControlsHeightPx: Float,
    modeSelectorHeightPx: Float = 0f,
    previewView: PreviewView,
    captureStyle: CaptureStyle,
    modifier: Modifier = Modifier,
    content: @Composable (frame: ViewfinderFrame, frameModifier: Modifier) -> Unit,
) {
    val colors = cameraColors
    val density = LocalDensity.current
    val previewLayerPaint = remember(captureStyle) {
        CaptureStyleProcessor.colorFilterFor(captureStyle)?.let { colorFilter ->
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                this.colorFilter = colorFilter
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val frame = remember(aspectRatio, screenWidthPx, screenHeightPx, topBarHeightPx, bottomBarHeightPx, bottomControlsHeightPx, modeSelectorHeightPx) {
            computeViewfinderFrame(
                aspectRatio = aspectRatio,
                screenWidthPx = screenWidthPx,
                screenHeightPx = screenHeightPx,
                topBarHeightPx = topBarHeightPx,
                bottomBarHeightPx = bottomBarHeightPx,
                bottomControlsHeightPx = bottomControlsHeightPx,
                modeSelectorHeightPx = modeSelectorHeightPx,
            )
        }

        val frameLeftDp = with(density) { frame.left.toDp() }
        val frameTopDp = with(density) { frame.top.toDp() }
        val frameWidthDp = with(density) { frame.width.toDp() }
        val frameHeightDp = with(density) { frame.height.toDp() }

        // Top mask cover
        if (frame.top > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(frameTopDp)
                    .background(colors.background),
            )
        }

        // Left mask cover
        if (frame.left > 0f) {
            Box(
                modifier = Modifier
                    .offset(y = frameTopDp)
                    .width(frameLeftDp)
                    .height(frameHeightDp)
                    .background(colors.background),
            )
        }

        // Right mask cover
        if (frame.left + frame.width < screenWidthPx) {
            val rightBarWidth = with(density) { (screenWidthPx - frame.left - frame.width).toDp() }
            Box(
                modifier = Modifier
                    .offset(x = frameLeftDp + frameWidthDp, y = frameTopDp)
                    .width(rightBarWidth)
                    .height(frameHeightDp)
                    .background(colors.background),
            )
        }

        // Bottom mask cover
        val bottomBarTop = frame.top + frame.height
        if (bottomBarTop < screenHeightPx) {
            val bottomHeightDp = with(density) { (screenHeightPx - bottomBarTop).toDp() }
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(0, bottomBarTop.roundToInt())
                    }
                    .fillMaxWidth()
                    .height(bottomHeightDp)
                    .background(colors.background),
            )
        }

        // Viewfinder hosting AndroidView (PreviewView)
        Box(
            modifier = Modifier
                .offset(x = frameLeftDp, y = frameTopDp)
                .width(frameWidthDp)
                .height(frameHeightDp)
                .clipToBounds(),
        ) {
            AndroidView(
                factory = { previewView },
                update = { view ->
                    if (previewLayerPaint == null) {
                        view.setLayerType(View.LAYER_TYPE_NONE, null)
                    } else {
                        view.setLayerType(View.LAYER_TYPE_HARDWARE, previewLayerPaint)
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )

            val frameModifier = Modifier.fillMaxSize()
            content(frame, frameModifier)
        }
    }
}
