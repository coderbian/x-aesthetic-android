package com.xaesthetic.app.service.image

import com.xaesthetic.app.core.analysis.PhotoAnalysisInput
import com.xaesthetic.app.domain.CapturedPhoto

interface ImagePreprocessor {
    suspend fun prepare(photo: CapturedPhoto): PhotoAnalysisInput
}
