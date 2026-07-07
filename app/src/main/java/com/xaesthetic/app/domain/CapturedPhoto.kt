package com.xaesthetic.app.domain

import java.time.Instant

data class CapturedPhoto(
    val id: String,
    val filePath: String,
    val createdAt: Instant = Instant.now(),
    val metadata: CaptureMetadata = CaptureMetadata(),
    val evaluation: PhotoEvaluation? = null,
    val isFavorite: Boolean = false,
)
