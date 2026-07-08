package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PreviewHintRequestDto
import com.xaesthetic.app.data.remote.dto.PreviewHintResponseDto

interface RemotePreviewHintDataSource {
    suspend fun requestHint(request: PreviewHintRequestDto): PreviewHintResponseDto
}
