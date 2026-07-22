package com.xaesthetic.app.core

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import kotlin.math.abs

object BitmapUtils {
    fun loadRotatedBitmap(path: String): Bitmap? {
        val bitmap = BitmapFactory.decodeFile(path) ?: return null
        return try {
            val exif = ExifInterface(path)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                else -> return bitmap // No rotation needed
            }
            val rotated = Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
            )
            if (rotated !== bitmap) bitmap.recycle()
            rotated
        } catch (e: Exception) {
            e.printStackTrace()
            bitmap
        }
    }

    fun cropImageFileToAspectRatio(path: String, targetRatio: Float): Boolean {
        return processCapturedPhotoFile(path, targetRatio, false)
    }

    /**
     * Rotates the photo based on EXIF, crops it to the target aspect ratio (if not null),
     * and mirrors it horizontally if it was captured using the front camera.
     */
    fun processCapturedPhotoFile(
        path: String,
        targetRatio: Float?,
        isFrontCamera: Boolean,
        transform: (Bitmap) -> Bitmap = { it },
    ): Boolean {
        var orientedBitmap: Bitmap? = null
        var processedBitmap: Bitmap? = null
        var finalBitmap: Bitmap? = null
        try {
            orientedBitmap = loadRotatedBitmap(path) ?: return false

            val w = orientedBitmap.width
            val h = orientedBitmap.height

            val (cropWidth, cropHeight) = if (targetRatio != null) {
                if (w.toFloat() / h.toFloat() > targetRatio) {
                    val newW = (h * targetRatio).toInt()
                    Pair(newW, h)
                } else {
                    val newH = (w / targetRatio).toInt()
                    Pair(w, newH)
                }
            } else {
                Pair(w, h)
            }

            val startX = (w - cropWidth) / 2
            val startY = (h - cropHeight) / 2

            val matrix = Matrix()
            if (isFrontCamera) {
                // Mirror horizontally (scale X by -1)
                matrix.postScale(-1f, 1f)
            }

            processedBitmap = Bitmap.createBitmap(
                orientedBitmap,
                startX,
                startY,
                cropWidth,
                cropHeight,
                matrix,
                true
            )
            if (orientedBitmap !== processedBitmap) {
                orientedBitmap.recycle()
                orientedBitmap = null
            }
            finalBitmap = transform(processedBitmap)
            if (finalBitmap !== processedBitmap) {
                processedBitmap.recycle()
                processedBitmap = null
            }

            // Save back to file
            java.io.FileOutputStream(path).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }

            // Reset orientation to normal since the image is already saved rotated
            try {
                val newExif = ExifInterface(path)
                newExif.setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL.toString())
                newExif.saveAttributes()
            } catch (exifEx: Exception) {
                exifEx.printStackTrace()
            }

            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        } finally {
            finalBitmap?.takeUnless { it.isRecycled }?.recycle()
            processedBitmap
                ?.takeIf { it !== finalBitmap }
                ?.takeUnless { it.isRecycled }
                ?.recycle()
            orientedBitmap
                ?.takeIf { it !== processedBitmap && it !== finalBitmap }
                ?.takeUnless { it.isRecycled }
                ?.recycle()
        }
    }
}
