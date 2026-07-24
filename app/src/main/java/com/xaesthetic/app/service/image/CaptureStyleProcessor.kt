package com.xaesthetic.app.service.image

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import com.xaesthetic.app.domain.CaptureStyle
import kotlin.random.Random

object CaptureStyleProcessor {
    fun apply(source: Bitmap, style: CaptureStyle): Bitmap {
        val styleColorFilter = colorFilterFor(style) ?: return source

        val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = styleColorFilter
        }
        canvas.drawBitmap(source, 0f, 0f, paint)

        if (style == CaptureStyle.Film) {
            addFilmGrain(canvas, source.width, source.height)
        }
        return output
    }

    fun colorFilterFor(style: CaptureStyle): ColorMatrixColorFilter? {
        if (style == CaptureStyle.None || style == CaptureStyle.Natural) return null
        return ColorMatrixColorFilter(colorMatrixFor(style))
    }

    private fun colorMatrixFor(style: CaptureStyle): ColorMatrix {
        val matrix = ColorMatrix()
        when (style) {
            CaptureStyle.None,
            CaptureStyle.Natural -> Unit
            CaptureStyle.Vivid -> {
                matrix.setSaturation(1.22f)
                matrix.postConcat(contrastMatrix(1.06f, brightness = 1f))
            }
            CaptureStyle.Warm -> matrix.set(
                floatArrayOf(
                    1.06f, 0f, 0f, 0f, 3f,
                    0f, 1.02f, 0f, 0f, 1f,
                    0f, 0f, 0.91f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            )
            CaptureStyle.Film -> {
                matrix.setSaturation(0.88f)
                matrix.postConcat(contrastMatrix(1.08f, brightness = 4f))
            }
            CaptureStyle.Vintage -> matrix.set(
                floatArrayOf(
                    0.73f, 0.30f, 0.08f, 0f, 8f,
                    0.16f, 0.72f, 0.08f, 0f, 3f,
                    0.12f, 0.24f, 0.58f, 0f, -2f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            )
            CaptureStyle.BlackAndWhite -> {
                matrix.setSaturation(0f)
                matrix.postConcat(contrastMatrix(1.12f, brightness = 0f))
            }
        }
        return matrix
    }

    private fun contrastMatrix(contrast: Float, brightness: Float): ColorMatrix {
        val translate = (-0.5f * contrast + 0.5f) * 255f + brightness
        return ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
    }

    private fun addFilmGrain(canvas: Canvas, width: Int, height: Int) {
        val grainSize = 192
        val random = Random(width * 31 + height)
        val pixels = IntArray(grainSize * grainSize) {
            val value = random.nextInt(72, 184)
            Color.argb(24, value, value, value)
        }
        val grain = Bitmap.createBitmap(pixels, grainSize, grainSize, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(
            grain,
            null,
            android.graphics.Rect(0, 0, width, height),
            paint,
        )
        grain.recycle()
    }
}
