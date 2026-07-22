package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PreviewHintResponseDto
import com.xaesthetic.app.domain.PreviewCompositionGuide
import com.xaesthetic.app.domain.PreviewHintCategory
import com.xaesthetic.app.domain.PreviewHintResult
import com.xaesthetic.app.domain.PreviewProfessionalSettings
import com.xaesthetic.app.domain.WhiteBalanceMode

object PreviewHintMapper {
    fun toDomain(dto: PreviewHintResponseDto): PreviewHintResult = PreviewHintResult(
        message = dto.message,
        category = dto.category?.let(::parseCategory),
        confidence = dto.confidence,
        recommendedCompositionGuide = dto.recommendedCompositionGuide?.let(::parseCompositionGuide),
        professionalSettings = dto.professionalSettings?.let { settings ->
            PreviewProfessionalSettings(
                iso = settings.iso,
                exposureTimeNs = settings.exposureTimeNs,
                whiteBalanceMode = settings.whiteBalanceMode?.let(::parseWhiteBalanceMode),
                whiteBalanceTemperatureKelvin = settings.whiteBalanceTemperatureKelvin,
                exposureCompensation = settings.exposureCompensation,
            ).takeIf { it.hasAnyValue }
        },
    )

    private fun parseCategory(raw: String): PreviewHintCategory? = when (raw.lowercase()) {
        "lighting" -> PreviewHintCategory.LIGHTING
        "composition" -> PreviewHintCategory.COMPOSITION
        "exposure" -> PreviewHintCategory.EXPOSURE
        "focus" -> PreviewHintCategory.FOCUS
        "background" -> PreviewHintCategory.BACKGROUND
        else -> null
    }

    private fun parseCompositionGuide(raw: String): PreviewCompositionGuide? = when (raw.normalized()) {
        "ruleofthirds" -> PreviewCompositionGuide.RULE_OF_THIRDS
        "diagonal" -> PreviewCompositionGuide.DIAGONAL
        "triangle" -> PreviewCompositionGuide.TRIANGLE
        "lshape" -> PreviewCompositionGuide.L_SHAPE
        "radial" -> PreviewCompositionGuide.RADIAL
        "circle" -> PreviewCompositionGuide.CIRCLE
        "centered", "center" -> PreviewCompositionGuide.CENTERED
        else -> null
    }

    private fun parseWhiteBalanceMode(raw: String): WhiteBalanceMode? =
        WhiteBalanceMode.entries.firstOrNull { it.name.normalized() == raw.normalized() }

    private fun String.normalized(): String = lowercase().filter(Char::isLetterOrDigit)
}
