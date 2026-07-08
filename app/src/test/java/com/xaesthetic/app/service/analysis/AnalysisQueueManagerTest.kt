package com.xaesthetic.app.service.analysis

import com.xaesthetic.app.data.local.fake.FakeAnalysisJobRepository
import com.xaesthetic.app.data.local.fake.FakeLocalPhotoStore
import com.xaesthetic.app.data.local.fake.createFakeAnalysisCoordinator
import com.xaesthetic.app.domain.AnalysisJobStatus
import com.xaesthetic.app.domain.AnalysisStatus
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoEvaluation
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class AnalysisQueueManagerTest {
    @Test
    fun processQueue_updatesPendingPhotoToSuccess() = runTest {
        val photoStore = FakeLocalPhotoStore()
        val jobRepository = FakeAnalysisJobRepository()
        val photo = CapturedPhoto(
            id = "p1",
            filePath = "/files/photos/p1.jpg",
            evaluation = PhotoEvaluation(analysisStatus = AnalysisStatus.PENDING),
        )
        photoStore.save(photo)

        val queue = AnalysisQueueManager(
            localPhotoStore = photoStore,
            analysisJobRepository = jobRepository,
            analysisCoordinator = createFakeAnalysisCoordinator(photoStore),
        )

        queue.enqueue("p1") {}
        queue.processQueue()

        assertEquals(AnalysisStatus.SUCCESS, photoStore.getAll().first().evaluation?.analysisStatus)
        assertEquals(82, photoStore.getAll().first().evaluation?.overallScore)
        assertEquals(AnalysisJobStatus.SUCCESS, jobRepository.getByPhotoId("p1")?.status)
    }

    @Test
    fun retry_afterFailure_requeuesJob() = runTest {
        val photoStore = FakeLocalPhotoStore()
        val jobRepository = FakeAnalysisJobRepository()
        val photo = CapturedPhoto(
            id = "p1",
            filePath = "/files/photos/p1.jpg",
            evaluation = PhotoEvaluation(analysisStatus = AnalysisStatus.PENDING),
        )
        photoStore.save(photo)
        jobRepository.createJob("p1")

        val failingQueue = AnalysisQueueManager(
            localPhotoStore = photoStore,
            analysisJobRepository = jobRepository,
            analysisCoordinator = createFakeAnalysisCoordinator(photoStore, shouldFail = true),
            maxRetries = 0,
        )
        failingQueue.enqueue("p1") {}
        failingQueue.processQueue()

        assertEquals(AnalysisStatus.ERROR, photoStore.getAll().first().evaluation?.analysisStatus)
        assertEquals(AnalysisJobStatus.ERROR, jobRepository.getByPhotoId("p1")?.status)

        val successQueue = AnalysisQueueManager(
            localPhotoStore = photoStore,
            analysisJobRepository = jobRepository,
            analysisCoordinator = createFakeAnalysisCoordinator(photoStore),
        )
        successQueue.retry("p1") {}
        successQueue.processQueue()

        assertEquals(AnalysisStatus.SUCCESS, photoStore.getAll().first().evaluation?.analysisStatus)
        assertNotNull(jobRepository.getByPhotoId("p1"))
        assertEquals(AnalysisJobStatus.SUCCESS, jobRepository.getByPhotoId("p1")?.status)
    }
}
