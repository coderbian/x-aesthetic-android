package com.xaesthetic.app.service.image

import com.xaesthetic.app.domain.PostCaptureAnalysisRequest
import com.xaesthetic.app.domain.CapturedPhoto

interface ImagePreprocessor {
    suspend fun prepare(photo: CapturedPhoto): PostCaptureAnalysisRequest
}
