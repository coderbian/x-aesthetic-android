package com.xaesthetic.app.data.remote.dto

/**
 * Remote-layer input for Preview AI Hint. The active remote implementation
 * converts selected metadata into a text prompt and encodes [lowResImage] as
 * inline JPEG data; this object is not serialized wholesale.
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
