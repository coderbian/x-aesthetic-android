package com.xaesthetic.app.data.remote.dto

data class PhotoAnalysisResponseDto(
    val overallScore: Float,
    val lightingScore: Float,
    val compositionScore: Float,
    val subjectScore: Float,
    val backgroundScore: Float,
    val shortComment: String,
    val detailedComment: String,
    val mainSuggestion: String? = null,
    val provider: String = "fake",
)
