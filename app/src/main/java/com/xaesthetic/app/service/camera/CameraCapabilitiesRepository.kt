package com.xaesthetic.app.service.camera

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.util.Range
import com.xaesthetic.app.domain.CameraCapabilities
import com.xaesthetic.app.domain.CameraLensFacing
import com.xaesthetic.app.domain.FloatValueRange
import com.xaesthetic.app.domain.IntValueRange
import com.xaesthetic.app.domain.LongValueRange
import com.xaesthetic.app.domain.WhiteBalanceMode

class CameraCapabilitiesRepository(
    context: Context,
) {
    private val cameraManager = context.getSystemService(CameraManager::class.java)

    fun getCapabilities(lensFacing: CameraLensFacing): CameraCapabilities {
        val cameraId = findCameraId(lensFacing) ?: return CameraCapabilities.Default.copy(
            lensFacing = lensFacing,
            backCameraSupported = hasCamera(CameraLensFacing.Back),
            frontCameraSupported = hasCamera(CameraLensFacing.Front),
        )
        val characteristics = cameraManager.getCameraCharacteristics(cameraId)
        val aeModes = characteristics.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_MODES)
            ?.toSet()
            .orEmpty()
        val afModes = characteristics.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES)
            ?.toSet()
            .orEmpty()
        val requestCapabilities = characteristics
            .get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
            ?.toSet()
            .orEmpty()

        val isoRange = characteristics.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)
            ?.toIntValueRange()
        val exposureTimeRange = characteristics.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE)
            ?.toLongValueRange()
        val exposureStep = characteristics.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_STEP)
            ?.toFloat()
        val exposureRange = characteristics.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_RANGE)
            ?.takeIf { exposureStep != null && it.upper != it.lower }
            ?.let { range ->
                FloatValueRange(
                    min = range.lower * (exposureStep ?: 0f),
                    max = range.upper * (exposureStep ?: 0f),
                )
            }
        val minFocusDistance = characteristics.get(CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE)
            ?: 0f
        val maxAfRegions = characteristics.get(CameraCharacteristics.CONTROL_MAX_REGIONS_AF) ?: 0
        val maxDigitalZoom = characteristics.get(CameraCharacteristics.SCALER_AVAILABLE_MAX_DIGITAL_ZOOM)
            ?.takeIf { it >= 1f }
            ?: 1f

        return CameraCapabilities(
            lensFacing = lensFacing,
            backCameraSupported = hasCamera(CameraLensFacing.Back),
            frontCameraSupported = hasCamera(CameraLensFacing.Front),
            flashSupported = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true,
            zoomRatioRange = FloatValueRange(min = 1f, max = maxDigitalZoom),
            manualExposureSupported = requestCapabilities.contains(
                CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR,
            ) &&
                aeModes.contains(CameraCharacteristics.CONTROL_AE_MODE_OFF) &&
                isoRange != null &&
                exposureTimeRange != null,
            isoRange = isoRange,
            exposureTimeRangeNs = exposureTimeRange,
            whiteBalanceModes = characteristics.supportedWhiteBalanceModes(),
            manualWhiteBalanceSupported = characteristics.supportsManualWhiteBalance(),
            exposureCompensationRange = exposureRange,
            exposureCompensationStep = exposureStep,
            tapToFocusSupported = afModes.any {
                it == CameraCharacteristics.CONTROL_AF_MODE_AUTO ||
                    it == CameraCharacteristics.CONTROL_AF_MODE_MACRO ||
                    it == CameraCharacteristics.CONTROL_AF_MODE_CONTINUOUS_PICTURE
            },
            continuousFocusSupported = afModes.contains(
                CameraCharacteristics.CONTROL_AF_MODE_CONTINUOUS_PICTURE,
            ),
            multiFocusSupported = maxAfRegions > 0 && afModes.any {
                it == CameraCharacteristics.CONTROL_AF_MODE_AUTO ||
                    it == CameraCharacteristics.CONTROL_AF_MODE_CONTINUOUS_PICTURE
            },
            manualFocusSupported = minFocusDistance > 0f &&
                afModes.contains(CameraCharacteristics.CONTROL_AF_MODE_OFF),
            focusDistanceRange = if (minFocusDistance > 0f) {
                FloatValueRange(min = 0f, max = minFocusDistance)
            } else {
                null
            },
        )
    }

    private fun findCameraId(lensFacing: CameraLensFacing): String? {
        return cameraManager.cameraIdList.firstOrNull { cameraId ->
            val characteristics = cameraManager.getCameraCharacteristics(cameraId)
            characteristics.get(CameraCharacteristics.LENS_FACING) == lensFacing.toCamera2LensFacing()
        }
    }

    private fun hasCamera(lensFacing: CameraLensFacing): Boolean = findCameraId(lensFacing) != null
}

private fun CameraLensFacing.toCamera2LensFacing(): Int {
    return when (this) {
        CameraLensFacing.Back -> CameraCharacteristics.LENS_FACING_BACK
        CameraLensFacing.Front -> CameraCharacteristics.LENS_FACING_FRONT
    }
}

private fun Range<Int>.toIntValueRange(): IntValueRange = IntValueRange(
    min = lower,
    max = upper,
)

private fun Range<Long>.toLongValueRange(): LongValueRange = LongValueRange(
    min = lower,
    max = upper,
)

private fun CameraCharacteristics.supportedWhiteBalanceModes(): Set<WhiteBalanceMode> {
    val modes = get(CameraCharacteristics.CONTROL_AWB_AVAILABLE_MODES)?.toSet().orEmpty()
    val mapped = buildSet {
        if (modes.contains(CameraCharacteristics.CONTROL_AWB_MODE_AUTO)) {
            add(WhiteBalanceMode.Auto)
        }
        if (modes.contains(CameraCharacteristics.CONTROL_AWB_MODE_INCANDESCENT)) {
            add(WhiteBalanceMode.Incandescent)
        }
        if (modes.contains(CameraCharacteristics.CONTROL_AWB_MODE_FLUORESCENT)) {
            add(WhiteBalanceMode.Fluorescent)
        }
        if (modes.contains(CameraCharacteristics.CONTROL_AWB_MODE_DAYLIGHT)) {
            add(WhiteBalanceMode.Daylight)
        }
        if (modes.contains(CameraCharacteristics.CONTROL_AWB_MODE_CLOUDY_DAYLIGHT)) {
            add(WhiteBalanceMode.Cloudy)
        }
    }
    return mapped.ifEmpty { setOf(WhiteBalanceMode.Auto) }
}

private fun CameraCharacteristics.supportsManualWhiteBalance(): Boolean {
    val modes = get(CameraCharacteristics.CONTROL_AWB_AVAILABLE_MODES)?.toSet().orEmpty()
    return modes.contains(CameraCharacteristics.CONTROL_AWB_MODE_OFF)
}
