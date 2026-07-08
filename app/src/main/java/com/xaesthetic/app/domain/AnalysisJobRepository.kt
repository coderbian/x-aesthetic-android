package com.xaesthetic.app.domain

interface AnalysisJobRepository {
    suspend fun createJob(photoId: String): AnalysisJob

    suspend fun getByPhotoId(photoId: String): AnalysisJob?

    suspend fun getByStatus(status: AnalysisJobStatus): List<AnalysisJob>

    suspend fun save(job: AnalysisJob)

    suspend fun resetRunningToPending()

    suspend fun prepareForRetry(photoId: String): AnalysisJob?

    suspend fun deleteByPhotoId(photoId: String)
}
