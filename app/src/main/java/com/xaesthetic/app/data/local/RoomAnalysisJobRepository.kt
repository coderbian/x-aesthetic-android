package com.xaesthetic.app.data.local

import com.xaesthetic.app.data.local.room.AnalysisJobDao
import com.xaesthetic.app.data.local.room.AnalysisJobMappers
import com.xaesthetic.app.domain.AnalysisJob
import com.xaesthetic.app.domain.AnalysisJobRepository
import com.xaesthetic.app.domain.AnalysisJobStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.UUID

class RoomAnalysisJobRepository(
    private val analysisJobDao: AnalysisJobDao,
) : AnalysisJobRepository {

    override suspend fun createJob(photoId: String): AnalysisJob = withContext(Dispatchers.IO) {
        val now = Instant.now()
        val job = AnalysisJob(
            id = UUID.randomUUID().toString(),
            photoId = photoId,
            status = AnalysisJobStatus.PENDING,
            retryCount = 0,
            createdAt = now,
            updatedAt = now,
        )
        analysisJobDao.insert(AnalysisJobMappers.toEntity(job))
        job
    }

    override suspend fun getByPhotoId(photoId: String): AnalysisJob? = withContext(Dispatchers.IO) {
        analysisJobDao.getByPhotoId(photoId)?.let { AnalysisJobMappers.toDomain(it) }
    }

    override suspend fun getByStatus(status: AnalysisJobStatus): List<AnalysisJob> =
        withContext(Dispatchers.IO) {
            analysisJobDao.getByStatus(status.name).map { AnalysisJobMappers.toDomain(it) }
        }

    override suspend fun save(job: AnalysisJob): Unit = withContext(Dispatchers.IO) {
        analysisJobDao.update(AnalysisJobMappers.toEntity(job))
    }

    override suspend fun resetRunningToPending(): Unit = withContext(Dispatchers.IO) {
        analysisJobDao.resetRunningToPending(Instant.now().toEpochMilli())
    }

    override suspend fun prepareForRetry(photoId: String): AnalysisJob? = withContext(Dispatchers.IO) {
        val existing = analysisJobDao.getByPhotoId(photoId) ?: return@withContext null
        val now = Instant.now()
        val updated = AnalysisJobMappers.toDomain(existing).copy(
            status = AnalysisJobStatus.PENDING,
            retryCount = 0,
            updatedAt = now,
            errorMessage = null,
        )
        analysisJobDao.update(AnalysisJobMappers.toEntity(updated))
        updated
    }

    override suspend fun deleteByPhotoId(photoId: String): Unit = withContext(Dispatchers.IO) {
        analysisJobDao.deleteByPhotoId(photoId)
    }
}
