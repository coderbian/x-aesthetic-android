package com.xaesthetic.app.domain

data class ProCameraSettings(
    val iso: Int? = null,
    val exposureTimeNs: Long? = null,
    val whiteBalanceMode: WhiteBalanceMode = WhiteBalanceMode.Auto,
    val exposureCompensation: Float = 0f,
    val focusMode: ProFocusMode = ProFocusMode.Auto,
    val focusDistance: Float? = null,
) {
    fun clampedTo(capabilities: CameraCapabilities): ProCameraSettings {
        return copy(
            iso = iso?.let { capabilities.isoRange?.clamp(it) },
            exposureTimeNs = exposureTimeNs?.let { capabilities.exposureTimeRangeNs?.clamp(it) },
            whiteBalanceMode = whiteBalanceMode.takeIf { it in capabilities.whiteBalanceModes }
                ?: WhiteBalanceMode.Auto,
            exposureCompensation = capabilities.exposureCompensationRange
                ?.clamp(exposureCompensation)
                ?: 0f,
            focusMode = if (capabilities.manualFocusSupported || focusMode != ProFocusMode.Manual) {
                focusMode
            } else {
                ProFocusMode.Auto
            },
            focusDistance = focusDistance?.let { capabilities.focusDistanceRange?.clamp(it) },
        )
    }

    companion object {
        val Default = ProCameraSettings()
    }
}

enum class WhiteBalanceMode(val label: String) {
    Auto("Auto"),
    Incandescent("Incandescent"),
    Fluorescent("Fluorescent"),
    Daylight("Daylight"),
    Cloudy("Cloudy"),
}

enum class ProFocusMode(val label: String) {
    Auto("Auto"),
    TapToFocus("Tap"),
    Manual("Manual"),
}
