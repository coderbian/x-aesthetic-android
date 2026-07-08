package com.xaesthetic.app.data.local

import androidx.room.withTransaction
import com.xaesthetic.app.data.local.room.AppDatabase
import com.xaesthetic.app.data.local.room.PhotoMappers
import com.xaesthetic.app.domain.CapturedPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RoomLocalPhotoStore(
    private val database: AppDatabase,
) : LocalPhotoStore {

    override suspend fun save(photo: CapturedPhoto): CapturedPhoto = withContext(Dispatchers.IO) {
        database.withTransaction {
            val photoDao = database.photoDao()
            val metadataDao = database.captureMetadataDao()
            val evaluationDao = database.photoEvaluationDao()

            val existing = photoDao.getById(photo.id)
            val photoEntity = PhotoMappers.toPhotoEntity(photo)
            if (existing == null) {
                photoDao.insert(photoEntity)
            } else {
                photoDao.update(photoEntity)
            }

            metadataDao.insert(PhotoMappers.toMetadataEntity(photo.id, photo.metadata))

            photo.evaluation?.let { evaluation ->
                val existingEval = evaluationDao.getByPhotoId(photo.id)
                evaluationDao.insert(
                    PhotoMappers.toEvaluationEntity(
                        photoId = photo.id,
                        evaluation = evaluation,
                        existingId = existingEval?.id,
                        existingCreatedAt = existingEval?.createdAt,
                    ),
                )
            }

            photoDao.getWithDetails(photo.id)?.let { PhotoMappers.toDomain(it) } ?: photo
        }
    }

    override suspend fun getAll(): List<CapturedPhoto> = withContext(Dispatchers.IO) {
        database.photoDao()
            .getAllWithDetailsOnce()
            .map { PhotoMappers.toDomain(it) }
    }

    override suspend fun getDeleted(): List<CapturedPhoto> = withContext(Dispatchers.IO) {
        database.photoDao()
            .getDeletedWithDetailsOnce()
            .map { PhotoMappers.toDomain(it) }
    }

    override suspend fun delete(id: String): Unit = withContext(Dispatchers.IO) {
        val existing = database.photoDao().getById(id)
        if (existing != null) {
            database.photoDao().update(existing.copy(isDeleted = true))
        }
    }

    override suspend fun restore(id: String): Unit = withContext(Dispatchers.IO) {
        val existing = database.photoDao().getById(id)
        if (existing != null) {
            database.photoDao().update(existing.copy(isDeleted = false))
        }
    }

    override suspend fun deletePermanently(id: String): Unit = withContext(Dispatchers.IO) {
        database.photoDao().deleteById(id)
    }
}
