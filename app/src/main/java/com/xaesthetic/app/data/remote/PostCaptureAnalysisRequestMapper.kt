package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PostCaptureAnalysisRequestDto
import com.xaesthetic.app.domain.PostCaptureAnalysisRequest

object PostCaptureAnalysisRequestMapper {
    fun toDto(request: PostCaptureAnalysisRequest): PostCaptureAnalysisRequestDto =
        PostCaptureAnalysisRequestDto(
            photoId = request.photoId,
            image = request.image,
            captureMetadata = request.captureMetadata,
            targetStyle = request.targetStyle,
        )
}
