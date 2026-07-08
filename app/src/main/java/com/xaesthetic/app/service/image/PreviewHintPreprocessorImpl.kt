package com.xaesthetic.app.service.image

import android.content.Context
import android.graphics.Bitmap
import com.xaesthetic.app.core.BitmapUtils
import com.xaesthetic.app.domain.PreviewHintRequest
import com.xaesthetic.app.domain.PreviewHintSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class PreviewHintPreprocessorImpl(
    private val context: Context,
) : PreviewHintPreprocessor {

    override suspend fun prepare(snapshot: PreviewHintSnapshot): PreviewHintRequest = withContext(Dispatchers.Default) {
        val source = BitmapUtils.loadRotatedBitmap(snapshot.sourceImagePath)
            ?: throw IllegalStateException("Cannot decode preview snapshot: ${snapshot.sourceImagePath}")

        val maxEdge = 640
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
            val file = File(context.cacheDir, "preview_hint_${UUID.randomUUID()}.jpg")
            FileOutputStream(file).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 75, out)
            }
            file
        }

        if (scaled !== source) scaled.recycle()
        source.recycle()

        PreviewHintRequest.fromSnapshot(snapshot).copy(lowResImage = outputFile.absolutePath)
    }
}
