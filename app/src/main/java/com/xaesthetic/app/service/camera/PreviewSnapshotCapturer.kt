package com.xaesthetic.app.service.camera

import android.content.Context
import android.graphics.Bitmap
import androidx.camera.view.PreviewView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object PreviewSnapshotCapturer {
    suspend fun captureToCacheFile(
        context: Context,
        previewView: PreviewView,
    ): String {
        val bitmap = withContext(Dispatchers.Main) {
            previewView.bitmap ?: throw IllegalStateException("Camera preview is not ready for snapshot.")
        }

        return withContext(Dispatchers.IO) {
            try {
                val file = File(context.cacheDir, "preview_snapshot_${UUID.randomUUID()}.jpg")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                }
                file.absolutePath
            } finally {
                bitmap.recycle()
            }
        }
    }
}
