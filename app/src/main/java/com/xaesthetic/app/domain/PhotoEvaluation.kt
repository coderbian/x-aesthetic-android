package com.xaesthetic.app.domain

import com.xaesthetic.app.core.analysis.RuleFeedback

data class PhotoEvaluation(
    val overallScore: Int? = null,
    val summary: String = "",
    val feedback: List<RuleFeedback> = emptyList(),
    val metrics: Map<String, Float> = emptyMap(),
    val analyzer: String = "pending",
)
