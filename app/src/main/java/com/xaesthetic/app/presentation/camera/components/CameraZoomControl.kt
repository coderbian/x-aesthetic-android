package com.xaesthetic.app.presentation.camera.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.camera.CameraUiEvent
import com.xaesthetic.app.presentation.camera.CameraUiState
import com.xaesthetic.app.presentation.design.cameraColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun CameraZoomControl(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()

    var isDialActive by remember { mutableStateOf(false) }
    var hideJob by remember { mutableStateOf<Job?>(null) }

    // Capture latest zoomRatio in a ref to avoid stale closure inside gesture callbacks
    val zoomRatioRef = remember { mutableStateOf(state.zoomRatio) }
    zoomRatioRef.value = state.zoomRatio

    val minZoom = state.cameraCapabilities.zoomRatioRange.min
    val maxZoom = state.cameraCapabilities.zoomRatioRange.max

    // Dial geometry
    val radiusDp = 260.dp
    val radiusPx = with(density) { radiusDp.toPx() }
    val centerYOffsetDp = 10.dp
    val centerYPx = with(density) { centerYOffsetDp.toPx() }

    // Tick + drag sensitivity: each pixel of drag = this many zoom units
    val tickSpacingDp = 6.dp
    val tickSpacingPx = with(density) { tickSpacingDp.toPx() }
    val ticksPerUnit = 10
    // pixelsPerZoomUnit: dragging this many px moves zoom by 1.0
    val pixelsPerZoomUnit = ticksPerUnit * tickSpacingPx

    fun scheduleHide() {
        hideJob?.cancel()
        hideJob = coroutineScope.launch {
            delay(2500)
            isDialActive = false
        }
    }

    DisposableEffect(Unit) {
        onDispose { hideJob?.cancel() }
    }

    // Single Box covering the full 80dp area.
    // One pointerInput handles ALL gestures so nothing gets swallowed.
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    // Wait for the first finger down
                    val down = awaitFirstDown(requireUnconsumed = false)

                    // Accumulate horizontal drag on this pointer
                    var totalDragX = 0f

                    horizontalDrag(down.id) { change ->
                        val dx = change.positionChange().x
                        totalDragX += dx

                        // Open dial on first meaningful movement
                        if (!isDialActive && abs(totalDragX) > 8f) {
                            isDialActive = true
                        }

                        if (isDialActive) {
                            // -dx because dragging left (negative) should increase zoom
                            val deltaRatio = -dx / pixelsPerZoomUnit
                            val newRatio = (zoomRatioRef.value + deltaRatio).coerceIn(minZoom, maxZoom)
                            onEvent(CameraUiEvent.ZoomRatioChanged(newRatio))
                        }

                        change.consume()
                    }

                    // Drag ended
                    if (isDialActive) {
                        scheduleHide()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // ── Preset buttons (shown when dial is NOT active) ──────────────────
        AnimatedVisibility(
            visible = !isDialActive,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Row(
                modifier = Modifier.wrapContentSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                state.availableZoomOptions.forEach { zoom ->
                    val isSelected = zoom == state.selectedZoom &&
                        abs(state.zoomRatio - zoom.value) < 0.15f

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) Color(0x80000000) else Color(0x44000000)
                            )
                            .clickable { onEvent(CameraUiEvent.LensZoomSelected(zoom)) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = zoom.label,
                            color = if (isSelected) colors.active else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // ── Curved arc dial (shown when dial IS active) ──────────────────────
        AnimatedVisibility(
            visible = isDialActive,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val centerX = width / 2f
                val circleCenterY = centerYPx + radiusPx

                // 1. Dark dome background
                val domePath = Path().apply {
                    moveTo(0f, height)
                    val yLeft = (circleCenterY - sqrt(
                        (radiusPx * radiusPx - centerX * centerX).coerceAtLeast(0f)
                    ))
                    lineTo(0f, yLeft)
                    var x = 1f
                    while (x <= width) {
                        val rx = x - centerX
                        val insideCircle = rx * rx < radiusPx * radiusPx
                        val ry = if (insideCircle) {
                            circleCenterY - sqrt(radiusPx * radiusPx - rx * rx)
                        } else height
                        lineTo(x, ry)
                        x += 4f
                    }
                    lineTo(width, height)
                    close()
                }
                drawPath(domePath, color = Color(0x73090C11))

                // 2. Ticks along the arc
                val maxAngle = Math.toRadians(40.0).toFloat()
                val anglePerZoomUnit = ticksPerUnit * (tickSpacingPx / radiusPx)
                val visibleHalfRange = maxAngle / anglePerZoomUnit

                val currentZoom = zoomRatioRef.value
                val startZoom = maxOf(minZoom, currentZoom - visibleHalfRange)
                val endZoom = minOf(maxZoom, currentZoom + visibleHalfRange)

                var z = startZoom
                while (z <= endZoom + 0.001f) {
                    val theta = (z - currentZoom) * anglePerZoomUnit
                    if (abs(theta) <= maxAngle) {
                        val cosT = cos(theta)
                        val sinT = sin(theta)

                        val sx = centerX + radiusPx * sinT
                        val sy = circleCenterY - radiusPx * cosT

                        val isPreset = abs(z - 0.5f) < 0.05f || abs(z - 1.0f) < 0.05f ||
                            abs(z - 2.0f) < 0.05f || abs(z - 5.0f) < 0.05f || abs(z - 10.0f) < 0.05f
                        val isInt = abs(z - z.toInt()) < 0.05f
                        val isHalf = abs(z - z.toInt() - 0.5f) < 0.05f

                        val tickLen = when {
                            isPreset -> 14.dp.toPx()
                            isInt    -> 10.dp.toPx()
                            isHalf   -> 7.dp.toPx()
                            else     -> 4.dp.toPx()
                        }
                        val alpha = when {
                            isPreset -> 0.80f
                            isInt    -> 0.45f
                            else     -> 0.22f
                        }
                        val ex = sx - tickLen * sinT
                        val ey = sy + tickLen * cosT

                        drawLine(
                            color = Color.White.copy(alpha = alpha),
                            start = Offset(sx, sy),
                            end = Offset(ex, ey),
                            strokeWidth = if (isPreset) 1.6.dp.toPx() else 1.dp.toPx(),
                        )

                        // Label for preset positions
                        if (isPreset) {
                            val offsetPx = tickLen + 13.dp.toPx()
                            val lx = sx - offsetPx * sinT
                            val ly = sy + offsetPx * cosT

                            val (label, sub) = when {
                                abs(z - 0.5f)  < 0.05f -> "0,5"  to ""
                                abs(z - 1.0f)  < 0.05f -> "1"    to "26 MM"
                                abs(z - 2.0f)  < 0.05f -> "2"    to "52 MM"
                                abs(z - 5.0f)  < 0.05f -> "5"    to "130 MM"
                                abs(z - 10.0f) < 0.05f -> "10"   to "260 MM"
                                else -> "%.0f".format(z) to ""
                            }

                            rotate(
                                degrees = Math.toDegrees(theta.toDouble()).toFloat(),
                                pivot = Offset(lx, ly),
                            ) {
                                val numPaint = Paint().apply {
                                    color = android.graphics.Color.WHITE
                                    this.alpha = (0.80f * 255).toInt()
                                    textSize = 10.dp.toPx()
                                    textAlign = Paint.Align.CENTER
                                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                                }
                                drawContext.canvas.nativeCanvas.drawText(label, lx, ly, numPaint)

                                if (sub.isNotEmpty()) {
                                    val subPaint = Paint().apply {
                                        color = android.graphics.Color.WHITE
                                        this.alpha = (0.40f * 255).toInt()
                                        textSize = 6.dp.toPx()
                                        textAlign = Paint.Align.CENTER
                                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                                    }
                                    drawContext.canvas.nativeCanvas.drawText(sub, lx, ly + 8.dp.toPx(), subPaint)
                                }
                            }
                        }
                    }
                    z += 0.1f
                }

                // 3. Center pointer triangle (▼)
                val ptr = Path().apply {
                    moveTo(centerX, centerYPx + 2.dp.toPx())
                    lineTo(centerX - 5.dp.toPx(), centerYPx - 6.dp.toPx())
                    lineTo(centerX + 5.dp.toPx(), centerYPx - 6.dp.toPx())
                    close()
                }
                drawPath(ptr, color = colors.active)

                // 4. Current zoom value in yellow below pointer
                val zText = "%.1fx".format(currentZoom).replace('.', ',')
                val zt = Paint().apply {
                    color = android.graphics.Color.argb(255, 255, 213, 74)
                    textSize = 12.dp.toPx()
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                drawContext.canvas.nativeCanvas.drawText(zText, centerX, centerYPx + 18.dp.toPx(), zt)
            }
        }
    }
}
