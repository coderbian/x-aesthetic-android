package com.xaesthetic.app.data.remote.dto

/** Preview AI Hint response. Ephemeral and never persisted to Room. */
data class PreviewHintResponseDto(
    val message: String,
    val category: String? = null,
    val confidence: Float? = null,
    val recommendedCompositionGuide: String? = null,
    val professionalSettings: PreviewProfessionalSettingsDto? = null,
)

data class PreviewProfessionalSettingsDto(
    val iso: Int? = null,
    val exposureTimeNs: Long? = null,
    val whiteBalanceMode: String? = null,
    val whiteBalanceTemperatureKelvin: Int? = null,
    val exposureCompensation: Float? = null,
)
