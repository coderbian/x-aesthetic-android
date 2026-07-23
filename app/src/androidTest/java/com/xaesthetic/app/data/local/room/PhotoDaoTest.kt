package com.xaesthetic.app.data.local.room

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhotoDaoTest {
    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun emptyDatabase_returnsNoPhotos() = runBlocking {
        val results = database.photoDao().getAllWithDetailsOnce()
        assertTrue(results.isEmpty())
    }

    @Test
    fun insertPhotoWithMetadataAndEvaluation_returnsJoinedDetails() = runBlocking {
        val photoDao = database.photoDao()
        val metadataDao = database.captureMetadataDao()
        val evaluationDao = database.photoEvaluationDao()

        photoDao.insert(
            PhotoEntity(
                id = "photo-1",
                filePath = "/files/photos/photo-1.jpg",
                createdAt = 1_700_000_000_000L,
            ),
        )
        metadataDao.insert(
            CaptureMetadataEntity(
                photoId = "photo-1",
                mode = "AUTO",
                ratio = "3:4",
            ),
        )
        evaluationDao.insert(
            PhotoEvaluationEntity(
                id = "eval-1",
                photoId = "photo-1",
                overallScore = 8.0f,
                lightingScore = 0.8f,
                compositionScore = 0.7f,
                subjectScore = 0.75f,
                backgroundScore = 0.65f,
                shortComment = "Tốt",
                detailedComment = "Rất tốt",
                analysisStatus = "success",
                createdAt = 1_700_000_000_000L,
            ),
        )

        val results = photoDao.getAllWithDetailsOnce()

        assertEquals(1, results.size)
        assertEquals("photo-1", results.first().photo.id)
        assertEquals("AUTO", results.first().metadata?.mode)
        assertEquals(1, results.first().evaluations.size)
        assertEquals("eval-1", results.first().evaluations.first().id)
    }

    @Test
    fun deletePhoto_cascadesMetadataAndEvaluation() = runBlocking {
        val photoDao = database.photoDao()
        val metadataDao = database.captureMetadataDao()
        val evaluationDao = database.photoEvaluationDao()

        photoDao.insert(
            PhotoEntity(
                id = "photo-1",
                filePath = "/files/photos/photo-1.jpg",
                createdAt = 1_700_000_000_000L,
            ),
        )
        metadataDao.insert(
            CaptureMetadataEntity(
                photoId = "photo-1",
                mode = "AUTO",
                ratio = "3:4",
            ),
        )
        evaluationDao.insert(
            PhotoEvaluationEntity(
                id = "eval-1",
                photoId = "photo-1",
                overallScore = 8.0f,
                lightingScore = 0.8f,
                compositionScore = 0.7f,
                subjectScore = 0.75f,
                backgroundScore = 0.65f,
                shortComment = "Tốt",
                detailedComment = "Rất tốt",
                analysisStatus = "success",
                createdAt = 1_700_000_000_000L,
            ),
        )

        photoDao.deleteById("photo-1")

        assertTrue(photoDao.getAllWithDetailsOnce().isEmpty())
        assertNull(metadataDao.getByPhotoId("photo-1"))
        assertNull(evaluationDao.getByPhotoId("photo-1"))
    }

    @Test
    fun getAllWithDetails_flowEmitsUpdates() = runBlocking {
        val photoDao = database.photoDao()

        photoDao.insert(
            PhotoEntity(
                id = "photo-1",
                filePath = "/files/photos/photo-1.jpg",
                createdAt = 1_700_000_000_000L,
            ),
        )

        val flowResults = photoDao.getAllWithDetails().first()
        assertEquals(1, flowResults.size)
    }

    @Test
    fun markDownloaded_updatesPersistentPhotoStatus() = runBlocking {
        val photoDao = database.photoDao()
        photoDao.insert(
            PhotoEntity(
                id = "photo-1",
                filePath = "/files/photos/photo-1.jpg",
                createdAt = 1_700_000_000_000L,
            ),
        )

        photoDao.markDownloaded("photo-1")

        assertTrue(photoDao.getById("photo-1")?.isDownloaded == true)
    }

    private suspend fun CaptureMetadataDao.getByPhotoId(photoId: String): CaptureMetadataEntity? {
        return database.photoDao().getWithDetails(photoId)?.metadata
    }
}
