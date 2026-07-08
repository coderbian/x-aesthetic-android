package com.xaesthetic.app.core.analysis

import com.xaesthetic.app.domain.PostCaptureAnalysisRequest

interface AestheticRule {
    val id: String
    val name: String

    suspend fun evaluate(input: PostCaptureAnalysisRequest): List<RuleFeedback>
}
