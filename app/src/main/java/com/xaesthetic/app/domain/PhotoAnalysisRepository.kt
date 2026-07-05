package com.xaesthetic.app.domain

import com.xaesthetic.app.core.analysis.PhotoAnalysisInput

interface PhotoAnalysisRepository {
    suspend fun analyze(input: PhotoAnalysisInput): PhotoEvaluation
}
