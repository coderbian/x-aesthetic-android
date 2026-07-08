package com.xaesthetic.app.data.remote.dto

/**
 * Post-capture analysis API response — scores and comments.
 * Mapped to Room `photo_evaluations` via [com.xaesthetic.app.data.remote.PostCaptureAnalysisMapper].
 */
data class PostCaptureAnalysisResponseDto(
    val overallScore: Float,
    val lightingScore: Float,
    val compositionScore: Float,
    val subjectScore: Float,
    val backgroundScore: Float,
    val shortComment: String,
    val detailedComment: String,
    val mainSuggestion: String? = null,
    val provider: String? = null,
)
