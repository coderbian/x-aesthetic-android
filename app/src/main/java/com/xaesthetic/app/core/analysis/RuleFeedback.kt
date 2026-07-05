package com.xaesthetic.app.core.analysis

data class RuleFeedback(
    val source: String,
    val title: String,
    val message: String,
    val scoreImpact: Float? = null,
    val tags: List<String> = emptyList(),
)
