package com.xaesthetic.app.service.camera

import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.params.RggbChannelVector
import androidx.camera.camera2.interop.Camera2CameraControl
import androidx.camera.camera2.interop.CaptureRequestOptions
import androidx.camera.core.Camera
import com.xaesthetic.app.domain.CameraCapabilities
import com.xaesthetic.app.domain.ProCameraSettings
import com.xaesthetic.app.domain.ProFocusMode
import com.xaesthetic.app.domain.WhiteBalanceMode
import kotlin.math.roundToInt

class ManualCameraControl {
    fun apply(
        camera: Camera?,
        settings: ProCameraSettings,
        capabilities: CameraCapabilities,
    ) {
        if (camera == null) return

        val builder = CaptureRequestOptions.Builder()
        val manualExposureActive = capabilities.manualExposureSupported &&
            (settings.iso != null || settings.exposureTimeNs != null)

        if (manualExposureActive) {
            builder.setCaptureRequestOption(
                CaptureRequest.CONTROL_AE_MODE,
                CaptureRequest.CONTROL_AE_MODE_OFF,
            )
            settings.iso?.let { iso ->
                builder.setCaptureRequestOption(CaptureRequest.SENSOR_SENSITIVITY, iso)
            }
            settings.exposureTimeNs?.let { exposureTime ->
                builder.setCaptureRequestOption(CaptureRequest.SENSOR_EXPOSURE_TIME, exposureTime)
            }
        } else {
            builder.setCaptureRequestOption(
                CaptureRequest.CONTROL_AE_MODE,
                CaptureRequest.CONTROL_AE_MODE_ON,
            )
            applyExposureCompensation(builder, settings, capabilities)
        }

        applyWhiteBalance(builder, settings, capabilities)
        applyFocus(builder, settings, capabilities)

        Camera2CameraControl.from(camera.cameraControl)
            .addCaptureRequestOptions(builder.build())
    }

    fun resetAuto(camera: Camera?) {
        if (camera == null) return
        Camera2CameraControl.from(camera.cameraControl).clearCaptureRequestOptions()
    }

    private fun applyExposureCompensation(
        builder: CaptureRequestOptions.Builder,
        settings: ProCameraSettings,
        capabilities: CameraCapabilities,
    ) {
        val step = capabilities.exposureCompensationStep ?: return
        val range = capabilities.exposureCompensationRange ?: return
        val clamped = range.clamp(settings.exposureCompensation)
        val compensationSteps = (clamped / step).roundToInt()
        builder.setCaptureRequestOption(
            CaptureRequest.CONTROL_AE_EXPOSURE_COMPENSATION,
            compensationSteps,
        )
    }

    private fun applyWhiteBalance(
        builder: CaptureRequestOptions.Builder,
        settings: ProCameraSettings,
        capabilities: CameraCapabilities,
    ) {
        if (
            settings.whiteBalanceTemperatureKelvin != null &&
            capabilities.manualWhiteBalanceSupported
        ) {
            builder.setCaptureRequestOption(
                CaptureRequest.CONTROL_AWB_MODE,
                CaptureRequest.CONTROL_AWB_MODE_OFF,
            )
            builder.setCaptureRequestOption(
                CaptureRequest.COLOR_CORRECTION_MODE,
                CaptureRequest.COLOR_CORRECTION_MODE_TRANSFORM_MATRIX,
            )
            builder.setCaptureRequestOption(
                CaptureRequest.COLOR_CORRECTION_GAINS,
                settings.whiteBalanceTemperatureKelvin.toRggbGains(),
            )
            return
        }

        val mode = if (settings.whiteBalanceMode in capabilities.whiteBalanceModes) {
            settings.whiteBalanceMode
        } else {
            WhiteBalanceMode.Auto
        }
        builder.setCaptureRequestOption(CaptureRequest.CONTROL_AWB_MODE, mode.toCamera2AwbMode())
    }

    private fun applyFocus(
        builder: CaptureRequestOptions.Builder,
        settings: ProCameraSettings,
        capabilities: CameraCapabilities,
    ) {
        when {
            settings.focusMode == ProFocusMode.Manual &&
                capabilities.manualFocusSupported &&
                settings.focusDistance != null -> {
                builder.setCaptureRequestOption(
                    CaptureRequest.CONTROL_AF_MODE,
                    CaptureRequest.CONTROL_AF_MODE_OFF,
                )
                builder.setCaptureRequestOption(
                    CaptureRequest.LENS_FOCUS_DISTANCE,
                    capabilities.focusDistanceRange?.clamp(settings.focusDistance)
                        ?: settings.focusDistance,
                )
            }
            settings.focusMode == ProFocusMode.Multi && capabilities.multiFocusSupported -> {
                builder.setCaptureRequestOption(
                    CaptureRequest.CONTROL_AF_MODE,
                    CaptureRequest.CONTROL_AF_MODE_AUTO,
                )
            }
            settings.focusMode == ProFocusMode.Continuous && capabilities.continuousFocusSupported -> {
                builder.setCaptureRequestOption(
                    CaptureRequest.CONTROL_AF_MODE,
                    CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE,
                )
            }
            else -> {
                builder.setCaptureRequestOption(
                    CaptureRequest.CONTROL_AF_MODE,
                    CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE,
                )
            }
        }
    }
}

private fun Int.toRggbGains(): RggbChannelVector {
    val normalized = ((this - 2500).coerceIn(0, 5500)) / 5500f
    val red = 2.2f - normalized * 0.8f
    val blue = 1.2f + normalized * 0.9f
    return RggbChannelVector(red, 1f, 1f, blue)
}

private fun WhiteBalanceMode.toCamera2AwbMode(): Int {
    return when (this) {
        WhiteBalanceMode.Auto -> CaptureRequest.CONTROL_AWB_MODE_AUTO
        WhiteBalanceMode.Incandescent -> CaptureRequest.CONTROL_AWB_MODE_INCANDESCENT
        WhiteBalanceMode.Fluorescent -> CaptureRequest.CONTROL_AWB_MODE_FLUORESCENT
        WhiteBalanceMode.Daylight -> CaptureRequest.CONTROL_AWB_MODE_DAYLIGHT
        WhiteBalanceMode.Cloudy -> CaptureRequest.CONTROL_AWB_MODE_CLOUDY_DAYLIGHT
    }
}
