package com.xaesthetic.app.service.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.CaptureMetadata
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class ImagePreprocessorImplTest {
    private lateinit var context: Context
    private lateinit var preprocessor: ImagePreprocessorImpl
    private val tempFiles = mutableListOf<File>()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        preprocessor = ImagePreprocessorImpl(context)
    }

    @After
    fun tearDown() {
        tempFiles.forEach { it.delete() }
    }

    @Test
    fun prepare_createsSmallerPreprocessedFile() = runBlocking {
        val sourceFile = createLargeCaptureFile(width = 2400, height = 1600, quality = 95)
        val photo = CapturedPhoto(
            id = "prep-test-1",
            filePath = sourceFile.absolutePath,
            metadata = CaptureMetadata(captureMode = "AUTO"),
        )

        val input = preprocessor.prepare(photo)
        val preprocessed = File(input.preprocessedFilePath!!)
        tempFiles.add(preprocessed)

        assertEquals(photo.id, input.photoId)
        assertEquals(sourceFile.absolutePath, input.filePath)
        assertTrue(preprocessed.exists())
        assertTrue(preprocessed.length() < sourceFile.length())
        assertNotNull(input.preprocessedFilePath)
    }

    private fun createLargeCaptureFile(width: Int, height: Int, quality: Int): File {
        val file = File(context.cacheDir, "capture_preprocess_${System.currentTimeMillis()}.jpg")
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.BLUE)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        bitmap.recycle()
        tempFiles.add(file)
        return file
    }
}
