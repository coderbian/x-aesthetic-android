package com.xaesthetic.app.service.image

import android.content.Context
import android.graphics.Bitmap
import com.xaesthetic.app.core.BitmapUtils
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PostCaptureAnalysisRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ImagePreprocessorImpl(
    private val context: Context,
) : ImagePreprocessor {

    override suspend fun prepare(photo: CapturedPhoto): PostCaptureAnalysisRequest = withContext(Dispatchers.Default) {
        val source = BitmapUtils.loadRotatedBitmap(photo.filePath)
            ?: throw IllegalStateException("Cannot decode image for analysis: ${photo.filePath}")

        val maxEdge = 1280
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

        val outputFile = withContext(Dispatchers.IO) {
            val file = File(context.cacheDir, "analysis_${photo.id}.jpg")
            FileOutputStream(file).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            file
        }

        if (scaled !== source) scaled.recycle()
        source.recycle()

        PostCaptureAnalysisRequest(
            photoId = photo.id,
            image = outputFile.absolutePath,
            captureMetadata = photo.metadata,
            targetStyle = photo.targetStyle,
        )
    }
}
