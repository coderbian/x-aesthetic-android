package com.xaesthetic.app.core.analysis

interface AestheticRule {
    val id: String
    val description: String

    suspend fun evaluate(input: PhotoAnalysisInput): List<RuleFeedback>
}
