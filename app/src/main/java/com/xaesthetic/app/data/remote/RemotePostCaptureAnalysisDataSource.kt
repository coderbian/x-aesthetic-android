package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PostCaptureAnalysisRequestDto
import com.xaesthetic.app.data.remote.dto.PostCaptureAnalysisResponseDto

interface RemotePostCaptureAnalysisDataSource {
    suspend fun analyze(request: PostCaptureAnalysisRequestDto): PostCaptureAnalysisResponseDto
}
