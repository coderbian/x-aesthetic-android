package com.xaesthetic.app.domain

import java.time.Instant

data class CaptureMetadata(
    val capturedAt: Instant = Instant.now(),
    val aspectRatio: String? = null,
    val exposureCompensation: Float? = null,
    val horizonAngleDegrees: Float? = null,
    val contextLabel: String? = null,
)
