package com.xaesthetic.app.domain

import java.time.Instant

data class CaptureMetadata(
    val capturedAt: Instant = Instant.now(),
    val captureMode: String? = null,
    val aspectRatio: String? = null,
    val compositionGuide: String? = null,
    val timerSeconds: Int? = null,
    val iso: Int? = null,
    val exposureTimeNs: Long? = null,
    val whiteBalanceMode: String? = null,
    val whiteBalanceTemperatureKelvin: Int? = null,
    val exposureCompensation: Float? = null,
    val focusMode: String? = null,
    val focusDistance: Float? = null,
    val horizonAngleDegrees: Float? = null,
    val contextLabel: String? = null,
    val lensZoom: String? = null,
    val flashMode: String? = null,
    val targetStyle: String? = null,
    val deviceModel: String? = null,
    val viewfinderTopBarHeightPx: Float? = null,
    val viewfinderBottomBarHeightPx: Float? = null,
    val viewfinderBottomControlsHeightPx: Float? = null,
    val viewfinderModeSelectorTopPx: Float? = null,
)
