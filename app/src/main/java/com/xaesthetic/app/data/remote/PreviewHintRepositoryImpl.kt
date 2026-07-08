package com.xaesthetic.app.data.remote

import com.xaesthetic.app.domain.PreviewHintRepository
import com.xaesthetic.app.domain.PreviewHintRequest
import com.xaesthetic.app.domain.PreviewHintResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PreviewHintRepositoryImpl(
    private val remote: RemotePreviewHintDataSource,
) : PreviewHintRepository {

    override suspend fun requestHint(request: PreviewHintRequest): PreviewHintResult =
        withContext(Dispatchers.IO) {
            val dto = remote.requestHint(PreviewHintRequestMapper.toDto(request))
            PreviewHintMapper.toDomain(dto)
        }
}
