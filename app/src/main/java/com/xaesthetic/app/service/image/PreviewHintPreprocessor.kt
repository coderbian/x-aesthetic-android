package com.xaesthetic.app.service.image

import com.xaesthetic.app.domain.PreviewHintRequest
import com.xaesthetic.app.domain.PreviewHintSnapshot

interface PreviewHintPreprocessor {
    suspend fun prepare(snapshot: PreviewHintSnapshot): PreviewHintRequest
}
