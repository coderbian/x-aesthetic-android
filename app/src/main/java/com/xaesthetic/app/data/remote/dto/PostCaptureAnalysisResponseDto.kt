package com.xaesthetic.app.data.remote.dto

/**
 * Post-capture analysis API response — factor scores and comments.
 * [overallScore] is **not** returned by the API; app computes it from factor scores.
 * Mapped to Room `photo_evaluations` via [com.xaesthetic.app.data.remote.PostCaptureAnalysisMapper].
 */
data class PostCaptureAnalysisResponseDto(
    val lightingScore: Float,
    val compositionScore: Float,
    val subjectScore: Float,
    val backgroundScore: Float,
    val shortComment: String,
    val detailedComment: String,
    val mainSuggestion: String? = null,
    val provider: String? = null,
    val contextLabel: String? = null,
)
