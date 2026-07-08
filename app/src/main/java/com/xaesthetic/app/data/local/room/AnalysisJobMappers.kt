package com.xaesthetic.app.data.local.room

import com.xaesthetic.app.domain.AnalysisJob
import com.xaesthetic.app.domain.AnalysisJobStatus
import java.time.Instant

object AnalysisJobMappers {
    fun toEntity(job: AnalysisJob): AnalysisJobEntity =
        AnalysisJobEntity(
            id = job.id,
            photoId = job.photoId,
            status = job.status.name,
            retryCount = job.retryCount,
            createdAt = job.createdAt.toEpochMilli(),
            updatedAt = job.updatedAt.toEpochMilli(),
            errorMessage = job.errorMessage,
        )

    fun toDomain(entity: AnalysisJobEntity): AnalysisJob =
        AnalysisJob(
            id = entity.id,
            photoId = entity.photoId,
            status = AnalysisJobStatus.valueOf(entity.status),
            retryCount = entity.retryCount,
            createdAt = Instant.ofEpochMilli(entity.createdAt),
            updatedAt = Instant.ofEpochMilli(entity.updatedAt),
            errorMessage = entity.errorMessage,
        )
}
