package com.xaesthetic.app.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

@RunWith(AndroidJUnit4::class)
class PhotoFileStorageTest {
    private lateinit var context: Context
    private lateinit var storage: PhotoFileStorageImpl
    private val createdIds = mutableListOf<String>()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        storage = PhotoFileStorageImpl(context)
    }

    @After
    fun tearDown() {
        runBlocking {
            createdIds.forEach { storage.deletePhotoFiles(it) }
        }
    }

    @Test
    fun persistCapturedPhoto_copiesFileAndCreatesThumbnail() = runBlocking {
        val tempFile = createTempCaptureFile()
        val photoId = storage.generatePhotoId()
        createdIds.add(photoId)

        val persisted = storage.persistCapturedPhoto(tempFile.absolutePath, photoId)

        assertEquals(photoId, persisted.photoId)
        assertTrue(File(persisted.filePath).exists())
        assertTrue(File(persisted.thumbnailPath).exists())
        assertTrue(tempFile.exists())
    }

    @Test
    fun deletePhotoFiles_removesFullAndThumbnail() = runBlocking {
        val tempFile = createTempCaptureFile()
        val photoId = storage.generatePhotoId()

        val persisted = storage.persistCapturedPhoto(tempFile.absolutePath, photoId)
        storage.deletePhotoFiles(photoId)

        assertFalse(File(persisted.filePath).exists())
        assertFalse(File(persisted.thumbnailPath).exists())
    }

    @Test
    fun cleanupAbandonedTempFiles_removesCaptureFilesInCache() = runBlocking {
        val tempFile = createTempCaptureFile()

        storage.cleanupAbandonedTempFiles()

        assertFalse(tempFile.exists())
    }

    private fun createTempCaptureFile(): File {
        val file = File(context.cacheDir, "capture_test_${System.currentTimeMillis()}.jpg")
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.BLUE)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        bitmap.recycle()
        return file
    }
}
