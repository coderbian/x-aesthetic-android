package com.xaesthetic.app.data.remote

import com.xaesthetic.app.core.analysis.PhotoAnalysisInput
import com.xaesthetic.app.domain.PhotoEvaluation

interface RemotePhotoAnalysisDataSource {
    suspend fun analyze(input: PhotoAnalysisInput): PhotoEvaluation
}
