package com.xaesthetic.app.domain

import java.time.Instant

enum class AnalysisJobStatus {
    PENDING,
    RUNNING,
    SUCCESS,
    ERROR,
}

data class AnalysisJob(
    val id: String,
    val photoId: String,
    val status: AnalysisJobStatus,
    val retryCount: Int,
    val createdAt: Instant,
    val updatedAt: Instant,
    val errorMessage: String? = null,
)
