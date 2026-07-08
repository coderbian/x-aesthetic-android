package com.xaesthetic.app.data.remote

import com.xaesthetic.app.domain.PostCaptureAnalysisRequest
import com.xaesthetic.app.domain.PhotoAnalysisRepository
import com.xaesthetic.app.domain.PhotoEvaluation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PhotoAnalysisRepositoryImpl(
    private val remote: RemotePostCaptureAnalysisDataSource,
) : PhotoAnalysisRepository {

    override suspend fun analyze(request: PostCaptureAnalysisRequest): PhotoEvaluation =
        withContext(Dispatchers.IO) {
            val dto = remote.analyze(PostCaptureAnalysisRequestMapper.toDto(request))
            PostCaptureAnalysisMapper.toDomain(dto)
        }
}
