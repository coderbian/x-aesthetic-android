package com.xaesthetic.app.data.local.fake

import com.xaesthetic.app.domain.AnalysisJob
import com.xaesthetic.app.domain.AnalysisJobRepository
import com.xaesthetic.app.domain.AnalysisJobStatus
import java.time.Instant
import java.util.UUID

class FakeAnalysisJobRepository : AnalysisJobRepository {
    private val jobs = mutableListOf<AnalysisJob>()

    override suspend fun createJob(photoId: String): AnalysisJob {
        val now = Instant.now()
        val job = AnalysisJob(
            id = UUID.randomUUID().toString(),
            photoId = photoId,
            status = AnalysisJobStatus.PENDING,
            retryCount = 0,
            createdAt = now,
            updatedAt = now,
        )
        jobs.removeAll { it.photoId == photoId }
        jobs.add(job)
        return job
    }

    override suspend fun getByPhotoId(photoId: String): AnalysisJob? =
        jobs.find { it.photoId == photoId }

    override suspend fun getByStatus(status: AnalysisJobStatus): List<AnalysisJob> =
        jobs.filter { it.status == status }.sortedBy { it.createdAt }

    override suspend fun save(job: AnalysisJob) {
        val index = jobs.indexOfFirst { it.id == job.id }
        if (index >= 0) {
            jobs[index] = job
        } else {
            jobs.add(job)
        }
    }

    override suspend fun resetRunningToPending() {
        val now = Instant.now()
        jobs.replaceAll { job ->
            if (job.status == AnalysisJobStatus.RUNNING) {
                job.copy(status = AnalysisJobStatus.PENDING, updatedAt = now)
            } else {
                job
            }
        }
    }

    override suspend fun prepareForRetry(photoId: String): AnalysisJob? {
        val index = jobs.indexOfFirst { it.photoId == photoId }
        if (index < 0) return null
        val now = Instant.now()
        val updated = jobs[index].copy(
            status = AnalysisJobStatus.PENDING,
            retryCount = 0,
            updatedAt = now,
            errorMessage = null,
        )
        jobs[index] = updated
        return updated
    }

    override suspend fun deleteByPhotoId(photoId: String) {
        jobs.removeAll { it.photoId == photoId }
    }
}
