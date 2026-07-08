package com.xaesthetic.app.data.local

import java.io.File

data class PersistedPhotoFiles(
    val photoId: String,
    val filePath: String,
    val thumbnailPath: String,
)

interface PhotoFileStorage {
    fun generatePhotoId(): String
    suspend fun persistCapturedPhoto(tempFilePath: String, photoId: String? = null): PersistedPhotoFiles
    suspend fun createThumbnail(sourceFile: File, photoId: String): File
    suspend fun deletePhotoFiles(photoId: String)
    suspend fun deleteTempFile(tempFilePath: String)
    suspend fun cleanupAbandonedTempFiles()
}
