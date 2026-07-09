package com.xaesthetic.app.domain

import com.xaesthetic.app.core.analysis.RuleFeedback
import java.time.Instant

data class PhotoEvaluation(
    val overallScore: Int? = null,
    val lightingScore: Float = 0f,
    val compositionScore: Float = 0f,
    val subjectScore: Float = 0f,
    val backgroundScore: Float = 0f,
    val shortComment: String = "",
    val detailedComment: String = "",
    val mainSuggestion: String? = null,
    val analysisStatus: String = "idle",
    val createdAt: Instant? = null,
    val provider: String? = null,
    val feedback: List<RuleFeedback> = emptyList(),
    val contextLabel: String? = null,
) {
    val summary: String get() = shortComment

    val metrics: Map<String, Float>
        get() = mapOf(
            "lighting" to lightingScore,
            "composition" to compositionScore,
            "subject" to subjectScore,
            "background" to backgroundScore,
        )

    val analyzer: String get() = provider ?: "pending"
}
