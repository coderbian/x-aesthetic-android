package com.xaesthetic.app.domain

/**
 * Post-capture analysis request after image preprocessing.
 * Maps to backend `PostCaptureAnalysisRequestDto`.
 */
data class PostCaptureAnalysisRequest(
    val photoId: String,
    val image: String,
    val captureMetadata: CaptureMetadata,
    val targetStyle: String? = null,
)
