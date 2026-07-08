package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PreviewHintResponseDto
import com.xaesthetic.app.domain.PreviewHintCategory
import com.xaesthetic.app.domain.PreviewHintResult

object PreviewHintMapper {
    fun toDomain(dto: PreviewHintResponseDto): PreviewHintResult = PreviewHintResult(
        message = dto.message,
        category = dto.category?.let(::parseCategory),
        confidence = dto.confidence,
    )

    private fun parseCategory(raw: String): PreviewHintCategory? = when (raw.lowercase()) {
        "lighting" -> PreviewHintCategory.LIGHTING
        "composition" -> PreviewHintCategory.COMPOSITION
        "exposure" -> PreviewHintCategory.EXPOSURE
        "focus" -> PreviewHintCategory.FOCUS
        "background" -> PreviewHintCategory.BACKGROUND
        else -> null
    }
}
