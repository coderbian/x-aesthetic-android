package com.xaesthetic.app.data.local.fake

import com.xaesthetic.app.data.local.PersistedPhotoFiles
import com.xaesthetic.app.data.local.PhotoFileStorage
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class FakePhotoFileStorage(
    private val failOnPersist: Boolean = false,
) : PhotoFileStorage {
    val deletedPhotoIds = mutableListOf<String>()
    val deletedTempPaths = mutableListOf<String>()
  val persisted = ConcurrentHashMap<String, PersistedPhotoFiles>()

    override fun generatePhotoId(): String = UUID.randomUUID().toString()

    override suspend fun persistCapturedPhoto(
        tempFilePath: String,
        photoId: String?,
    ): PersistedPhotoFiles {
        if (failOnPersist) {
            throw IllegalStateException("Không thể lưu ảnh.")
        }
        val id = photoId ?: generatePhotoId()
        val result = PersistedPhotoFiles(
            photoId = id,
            filePath = "/files/photos/$id.jpg",
            thumbnailPath = "/files/photos/thumbnails/$id.jpg",
        )
        persisted[id] = result
        return result
    }

    override suspend fun createThumbnail(sourceFile: File, photoId: String): File =
        File("/files/photos/thumbnails/$photoId.jpg")

    override suspend fun deletePhotoFiles(photoId: String) {
        deletedPhotoIds.add(photoId)
        persisted.remove(photoId)
    }

    override suspend fun deleteTempFile(tempFilePath: String) {
        deletedTempPaths.add(tempFilePath)
    }

    override suspend fun cleanupAbandonedTempFiles() = Unit

    override suspend fun copyUriToTempFile(context: android.content.Context, uri: android.net.Uri): String {
        return "/cache/import_${UUID.randomUUID()}.jpg"
    }
}
