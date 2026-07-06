package com.xaesthetic.app.service.camera

import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.CaptureResult
import android.hardware.camera2.TotalCaptureResult
import com.xaesthetic.app.domain.LiveCameraReadout
import kotlin.math.roundToInt

class LiveCameraReadoutMonitor(
    private val onReadout: (LiveCameraReadout) -> Unit,
) {
    private var lastEmitAtMs: Long = 0L
    private var lastReadout: LiveCameraReadout = LiveCameraReadout.Empty

    val sessionCaptureCallback: CameraCaptureSession.CaptureCallback =
        object : CameraCaptureSession.CaptureCallback() {
            override fun onCaptureCompleted(
                session: CameraCaptureSession,
                request: CaptureRequest,
                result: TotalCaptureResult,
            ) {
                val iso = result.get(CaptureResult.SENSOR_SENSITIVITY)
                val exposureTimeNs = result.get(CaptureResult.SENSOR_EXPOSURE_TIME)
                val compensationSteps = result.get(CaptureResult.CONTROL_AE_EXPOSURE_COMPENSATION)
                val kelvin = result.estimateWhiteBalanceKelvin()

                if (iso == null && exposureTimeNs == null && compensationSteps == null && kelvin == null) {
                    return
                }

                val readout = LiveCameraReadout(
                    iso = iso,
                    exposureTimeNs = exposureTimeNs,
                    exposureCompensation = compensationSteps?.toFloat(),
                    whiteBalanceKelvin = kelvin,
                )

                val now = System.currentTimeMillis()
                if (readout == lastReadout || now - lastEmitAtMs < MIN_EMIT_INTERVAL_MS) {
                    return
                }

                lastReadout = readout
                lastEmitAtMs = now
                onReadout(readout)
            }
        }

    fun reset() {
        lastEmitAtMs = 0L
        lastReadout = LiveCameraReadout.Empty
    }

    private companion object {
        const val MIN_EMIT_INTERVAL_MS = 80L
    }
}

private fun TotalCaptureResult.estimateWhiteBalanceKelvin(): Int? {
    val gains = get(CaptureResult.COLOR_CORRECTION_GAINS) ?: return null
    val red = gains.red
    val blue = gains.blue
    if (red <= 0f || blue <= 0f) return null
    val ratio = (red / blue).coerceIn(0.25f, 4f)
    return (5500f / ratio).roundToInt().coerceIn(2500, 8000)
}
