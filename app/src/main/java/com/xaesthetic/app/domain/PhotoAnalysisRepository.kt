package com.xaesthetic.app.domain

interface PhotoAnalysisRepository {
    suspend fun analyze(request: PostCaptureAnalysisRequest): PhotoEvaluation
}
