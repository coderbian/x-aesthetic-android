package com.xaesthetic.app.data.remote.dto

import com.xaesthetic.app.domain.CaptureMetadata

/**
 * Post-capture analysis API request (Review / background queue).
 */
data class PostCaptureAnalysisRequestDto(
    val photoId: String,
    val image: String,
    val captureMetadata: CaptureMetadata,
    val targetStyle: String? = null,
    val instruction: String = AnalysisApiInstructions.POST_CAPTURE_ANALYSIS,
)
