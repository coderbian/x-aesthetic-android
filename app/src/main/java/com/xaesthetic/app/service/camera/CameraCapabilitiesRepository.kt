package com.xaesthetic.app.service.camera

import android.content.Context
import android.os.Build
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.util.Range
import com.xaesthetic.app.domain.CameraCapabilities
import com.xaesthetic.app.domain.CameraLensFacing
import com.xaesthetic.app.domain.FloatValueRange
import com.xaesthetic.app.domain.IntValueRange
import com.xaesthetic.app.domain.LongValueRange
import com.xaesthetic.app.domain.OpticalLensOption
import com.xaesthetic.app.domain.WhiteBalanceMode
import kotlin.math.abs

class CameraCapabilitiesRepository(
    context: Context,
) {
    private val cameraManager = context.getSystemService(CameraManager::class.java)

    fun getCapabilities(
        lensFacing: CameraLensFacing,
        activeCameraId: String? = null,
    ): CameraCapabilities {
        val cameraId = activeCameraId
            ?.takeIf { requestedCameraId ->
                runCatching {
                    cameraManager.getCameraCharacteristics(requestedCameraId)
                        .get(CameraCharacteristics.LENS_FACING) == lensFacing.toCamera2LensFacing()
                }.getOrDefault(false)
            }
            ?: findCameraId(lensFacing)
            ?: return CameraCapabilities.Default.copy(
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
            activeCameraId = cameraId,
            logicalMultiCameraSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                characteristics.physicalCameraIds.isNotEmpty(),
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
            opticalLensOptions = findOpticalLensOptions(lensFacing),
        )
    }

    private fun findCameraId(lensFacing: CameraLensFacing): String? {
        return cameraManager.cameraIdList.firstOrNull { cameraId ->
            val characteristics = cameraManager.getCameraCharacteristics(cameraId)
            characteristics.get(CameraCharacteristics.LENS_FACING) == lensFacing.toCamera2LensFacing()
        }
    }

    private fun hasCamera(lensFacing: CameraLensFacing): Boolean = findCameraId(lensFacing) != null

    private fun findOpticalLensOptions(lensFacing: CameraLensFacing): List<OpticalLensOption> {
        val primaryCameraId = findCameraId(lensFacing) ?: return emptyList()
        val focalLengths = cameraIdsIncludingPhysicalChildren().mapNotNull { cameraId ->
            val characteristics = runCatching {
                cameraManager.getCameraCharacteristics(cameraId)
            }.getOrNull() ?: return@mapNotNull null
            if (characteristics.get(CameraCharacteristics.LENS_FACING) != lensFacing.toCamera2LensFacing()) {
                return@mapNotNull null
            }
            val focalLength = characteristics
                .get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
                ?.minOrNull()
                ?: return@mapNotNull null
            val sensorWidth = characteristics
                .get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)
                ?.width
                ?.takeIf { it > 0f }
                ?: return@mapNotNull null
            CameraFocalLength(cameraId, focalLength / sensorWidth)
        }
        val primaryEquivalentFocalLength = focalLengths
            .firstOrNull { it.cameraId == primaryCameraId }
            ?.equivalentFocalLength
            ?: return emptyList()

        return focalLengths
            .map { lens ->
                OpticalLensOption(
                    cameraId = lens.cameraId,
                    zoomRatio = lens.equivalentFocalLength / primaryEquivalentFocalLength,
                    usePhysicalCameraId = lens.cameraId !in cameraManager.cameraIdList,
                )
            }
            .filter { it.zoomRatio in 0.3f..50f }
            .sortedBy { it.zoomRatio }
            .fold(mutableListOf()) { unique, option ->
                val existingIndex = unique.indexOfFirst { abs(it.zoomRatio - option.zoomRatio) < 0.08f }
                if (existingIndex == -1 || option.cameraId == primaryCameraId) {
                    if (existingIndex != -1) unique.removeAt(existingIndex)
                    unique += option
                }
                unique
            }
    }

    private fun cameraIdsIncludingPhysicalChildren(): Set<String> {
        val cameraIds = cameraManager.cameraIdList.toMutableSet()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            cameraManager.cameraIdList.forEach { cameraId ->
                val characteristics = cameraManager.getCameraCharacteristics(cameraId)
                cameraIds += characteristics.physicalCameraIds
            }
        }
        return cameraIds
    }
}

private data class CameraFocalLength(
    val cameraId: String,
    val equivalentFocalLength: Float,
)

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
