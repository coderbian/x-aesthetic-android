package com.xaesthetic.app.core.analysis

import com.xaesthetic.app.domain.CaptureMetadata

data class PhotoAnalysisInput(
    val photoId: String,
    val filePath: String,
    val metadata: CaptureMetadata,
    val targetStyle: String? = null,
)
