package com.xaesthetic.app.data.remote.dto

/**
 * Preview AI Hint API request (viewfinder coaching).
 * Not persisted to Room.
 */
data class PreviewHintRequestDto(
    val lowResImage: String,
    val mode: String? = null,
    val ratio: String? = null,
    val gridMode: String? = null,
    val lensZoom: String? = null,
    val flashMode: String? = null,
    val iso: Int? = null,
    val shutterSpeedNs: Long? = null,
    val whiteBalance: String? = null,
    val ev: Float? = null,
    val focusMode: String? = null,
    val focusDistance: Float? = null,
    val targetStyle: String? = null,
    val instruction: String = AnalysisApiInstructions.PREVIEW_HINT,
)
