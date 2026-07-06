package com.xaesthetic.app.domain

data class ProCameraSettings(
    val iso: Int? = null,
    val exposureTimeNs: Long? = null,
    val whiteBalanceMode: WhiteBalanceMode = WhiteBalanceMode.Auto,
    val whiteBalanceTemperatureKelvin: Int? = null,
    val exposureCompensation: Float = 0f,
    val focusMode: ProFocusMode = ProFocusMode.Continuous,
    val focusDistance: Float? = null,
) {
    fun clampedTo(capabilities: CameraCapabilities): ProCameraSettings {
        return copy(
            iso = iso?.let { capabilities.isoRange?.clamp(it) },
            exposureTimeNs = exposureTimeNs?.let { capabilities.exposureTimeRangeNs?.clamp(it) },
            whiteBalanceMode = whiteBalanceMode.takeIf { it in capabilities.whiteBalanceModes }
                ?: WhiteBalanceMode.Auto,
            whiteBalanceTemperatureKelvin = whiteBalanceTemperatureKelvin?.let {
                capabilities.whiteBalanceTemperatureRange.clamp(it)
            }.takeIf { capabilities.manualWhiteBalanceSupported },
            exposureCompensation = capabilities.exposureCompensationRange
                ?.clamp(exposureCompensation)
                ?: 0f,
            focusMode = when {
                focusMode == ProFocusMode.Manual && capabilities.manualFocusSupported -> focusMode
                focusMode == ProFocusMode.Multi && capabilities.multiFocusSupported -> focusMode
                focusMode == ProFocusMode.Continuous && capabilities.continuousFocusSupported -> focusMode
                capabilities.continuousFocusSupported -> ProFocusMode.Continuous
                capabilities.multiFocusSupported -> ProFocusMode.Multi
                capabilities.manualFocusSupported -> ProFocusMode.Manual
                else -> ProFocusMode.Continuous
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
    Continuous("AF-C"),
    Multi("AF-M"),
    Manual("M"),
}
