package com.xaesthetic.app.data.local

import android.content.ContentValues
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.xaesthetic.app.domain.CapturedPhoto
import java.io.File
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface DeviceGalleryExporter {
    suspend fun export(photo: CapturedPhoto)
}

class MediaStoreDeviceGalleryExporter(
    context: Context,
) : DeviceGalleryExporter {
    private val appContext = context.applicationContext

    override suspend fun export(photo: CapturedPhoto): Unit = withContext(Dispatchers.IO) {
        val source = File(photo.filePath)
        require(source.isFile) { "Không tìm thấy tệp ảnh để lưu về máy." }
        val mimeType = detectMimeType(source)

        val resolver = appContext.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName(photo, mimeType))
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            put(MediaStore.Images.Media.DATE_TAKEN, photo.createdAt.toEpochMilli())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/X-Aesthetic",
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val uri = resolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values,
        ) ?: error("Không thể tạo ảnh trong thư viện của thiết bị.")

        try {
            resolver.openOutputStream(uri, "w")?.use { output ->
                source.inputStream().use { input ->
                    input.copyTo(output)
                }
            } ?: error("Không thể ghi ảnh vào thư viện của thiết bị.")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val completedValues = ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }
                resolver.update(uri, completedValues, null, null)
            }
        } catch (error: Exception) {
            resolver.delete(uri, null, null)
            throw error
        }
    }

    private fun detectMimeType(source: File): String {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeFile(source.absolutePath, options)
        return options.outMimeType ?: "image/jpeg"
    }

    private fun displayName(photo: CapturedPhoto, mimeType: String): String {
        val timestamp = FILE_NAME_FORMATTER.format(
            photo.createdAt.atZone(ZoneId.systemDefault()),
        )
        val extension = when (mimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/heic" -> "heic"
            "image/heif" -> "heif"
            else -> "jpg"
        }
        return "XAesthetic_${timestamp}_${photo.id.take(8)}.$extension"
    }

    private companion object {
        val FILE_NAME_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
    }
}
