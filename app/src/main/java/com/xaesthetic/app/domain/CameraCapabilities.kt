package com.xaesthetic.app.domain

data class CameraCapabilities(
    val lensFacing: CameraLensFacing = CameraLensFacing.Back,
    val activeCameraId: String? = null,
    val logicalMultiCameraSupported: Boolean = false,
    val backCameraSupported: Boolean = true,
    val frontCameraSupported: Boolean = false,
    val flashSupported: Boolean = false,
    val zoomRatioRange: FloatValueRange = FloatValueRange.FixedOne,
    val manualExposureSupported: Boolean = false,
    val isoRange: IntValueRange? = null,
    val exposureTimeRangeNs: LongValueRange? = null,
    val whiteBalanceModes: Set<WhiteBalanceMode> = setOf(WhiteBalanceMode.Auto),
    val manualWhiteBalanceSupported: Boolean = false,
    val whiteBalanceTemperatureRange: IntValueRange = IntValueRange(min = 2500, max = 8000),
    val exposureCompensationRange: FloatValueRange? = null,
    val exposureCompensationStep: Float? = null,
    val tapToFocusSupported: Boolean = false,
    val continuousFocusSupported: Boolean = false,
    val multiFocusSupported: Boolean = false,
    val manualFocusSupported: Boolean = false,
    val focusDistanceRange: FloatValueRange? = null,
    /** Physical rear lenses reported by Camera2, normalized against the primary lens. */
    val opticalLensOptions: List<OpticalLensOption> = emptyList(),
) {
    val anyProControlSupported: Boolean
        get() = manualExposureSupported ||
            whiteBalanceModes.any { it != WhiteBalanceMode.Auto } ||
            manualWhiteBalanceSupported ||
            exposureCompensationRange != null ||
            tapToFocusSupported ||
            continuousFocusSupported ||
            multiFocusSupported ||
            manualFocusSupported

    val anyProFocusModeSupported: Boolean
        get() = continuousFocusSupported || multiFocusSupported || manualFocusSupported

    fun isProFocusModeSupported(mode: ProFocusMode): Boolean = when (mode) {
        ProFocusMode.Continuous -> continuousFocusSupported
        ProFocusMode.Multi -> multiFocusSupported
        ProFocusMode.Manual -> manualFocusSupported
    }

    fun preferredProFocusMode(): ProFocusMode? = when {
        continuousFocusSupported -> ProFocusMode.Continuous
        multiFocusSupported -> ProFocusMode.Multi
        manualFocusSupported -> ProFocusMode.Manual
        else -> null
    }

    companion object {
        val Default = CameraCapabilities()
    }
}

data class OpticalLensOption(
    val cameraId: String,
    val zoomRatio: Float,
    val usePhysicalCameraId: Boolean = false,
)

enum class CameraLensFacing {
    Back,
    Front,
}

data class IntValueRange(
    val min: Int,
    val max: Int,
) {
    fun clamp(value: Int): Int = value.coerceIn(min, max)
}

data class LongValueRange(
    val min: Long,
    val max: Long,
) {
    fun clamp(value: Long): Long = value.coerceIn(min, max)
}

data class FloatValueRange(
    val min: Float,
    val max: Float,
) {
    fun clamp(value: Float): Float = value.coerceIn(min, max)

    companion object {
        val FixedOne = FloatValueRange(min = 1f, max = 1f)
    }
}
