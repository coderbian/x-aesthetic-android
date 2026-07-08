package com.xaesthetic.app.data.remote.dto

/**
 * Preview AI Hint API response — hint text only, no scores.
 * Not persisted to Room.
 */
data class PreviewHintResponseDto(
    val message: String,
    val category: String? = null,
    val confidence: Float? = null,
)
