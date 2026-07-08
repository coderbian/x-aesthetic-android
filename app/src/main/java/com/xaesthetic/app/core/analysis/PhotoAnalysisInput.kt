package com.xaesthetic.app.core.analysis

import com.xaesthetic.app.domain.CaptureMetadata

data class PhotoAnalysisInput(
    val photoId: String,
    val filePath: String,
    val preprocessedFilePath: String? = null,
    val metadata: CaptureMetadata,
    val targetStyle: String? = null,
)
