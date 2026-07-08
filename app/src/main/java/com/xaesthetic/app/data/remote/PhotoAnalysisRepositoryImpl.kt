package com.xaesthetic.app.data.remote

import com.xaesthetic.app.core.analysis.PhotoAnalysisInput
import com.xaesthetic.app.domain.PhotoAnalysisRepository
import com.xaesthetic.app.domain.PhotoEvaluation

class PhotoAnalysisRepositoryImpl(
    private val remote: RemotePhotoAnalysisDataSource,
) : PhotoAnalysisRepository {

    override suspend fun analyze(input: PhotoAnalysisInput): PhotoEvaluation {
        return remote.analyze(input)
    }
}
