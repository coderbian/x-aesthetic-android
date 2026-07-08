package com.xaesthetic.app.data.local

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.xaesthetic.app.core.BitmapUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class PhotoFileStorageImpl(
    private val context: Context,
) : PhotoFileStorage {

    private val photosDir: File
        get() = File(context.filesDir, "photos").also { it.mkdirs() }

    private val thumbnailsDir: File
        get() = File(context.filesDir, "photos/thumbnails").also { it.mkdirs() }

    override fun generatePhotoId(): String = UUID.randomUUID().toString()

    override suspend fun persistCapturedPhoto(
        tempFilePath: String,
        photoId: String?,
    ): PersistedPhotoFiles = withContext(Dispatchers.IO) {
        val tempFile = File(tempFilePath)
        require(tempFile.exists()) { "Temp capture file does not exist: $tempFilePath" }

        val id = photoId ?: generatePhotoId()
        val destFile = File(photosDir, "$id.jpg")
        tempFile.copyTo(destFile, overwrite = false)

        val thumbnailFile = createThumbnail(destFile, id)

        PersistedPhotoFiles(
            photoId = id,
            filePath = destFile.absolutePath,
            thumbnailPath = thumbnailFile.absolutePath,
        )
    }

    override suspend fun createThumbnail(sourceFile: File, photoId: String): File =
        withContext(Dispatchers.Default) {
            val thumbnailFile = File(thumbnailsDir, "$photoId.jpg")
            val source = BitmapUtils.loadRotatedBitmap(sourceFile.absolutePath)
                ?: throw IllegalStateException("Cannot decode source image for thumbnail")

            val maxEdge = 512
            val scale = minOf(
                maxEdge.toFloat() / source.width,
                maxEdge.toFloat() / source.height,
                1f,
            )
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    source,
                    (source.width * scale).toInt(),
                    (source.height * scale).toInt(),
                    true,
                )
            } else {
                source
            }

            FileOutputStream(thumbnailFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }

            if (scaled !== source) scaled.recycle()
            source.recycle()

            thumbnailFile
        }

    override suspend fun deletePhotoFiles(photoId: String): Unit = withContext(Dispatchers.IO) {
        File(photosDir, "$photoId.jpg").delete()
        File(thumbnailsDir, "$photoId.jpg").delete()
    }

    override suspend fun deleteTempFile(tempFilePath: String): Unit = withContext(Dispatchers.IO) {
        File(tempFilePath).delete()
    }

    override suspend fun cleanupAbandonedTempFiles(): Unit = withContext(Dispatchers.IO) {
        context.cacheDir
            .listFiles { file -> 
                (file.name.startsWith("capture_") || file.name.startsWith("import_")) && file.name.endsWith(".jpg")
            }
            ?.forEach { it.delete() }
    }

    override suspend fun copyUriToTempFile(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "import_${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(tempFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        } ?: throw IllegalArgumentException("Cannot open input stream for Uri: $uri")
        tempFile.absolutePath
    }
}
