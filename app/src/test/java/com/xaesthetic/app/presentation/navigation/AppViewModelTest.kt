package com.xaesthetic.app.presentation.navigation

import androidx.lifecycle.SavedStateHandle
import com.xaesthetic.app.data.local.fake.FakeDashboardProgressRepository
import com.xaesthetic.app.data.local.fake.FakeDeviceGalleryExporter
import com.xaesthetic.app.data.local.fake.FakeLocalPhotoStore
import com.xaesthetic.app.data.local.fake.FakePhotoFileStorage
import com.xaesthetic.app.data.local.fake.createFakeAnalysisCoordinator
import com.xaesthetic.app.data.local.fake.createFakeAnalysisQueueManager
import com.xaesthetic.app.domain.AnalysisStatus
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.DashboardProgressState
import com.xaesthetic.app.domain.PhotoEvaluation
import com.xaesthetic.app.service.analysis.AnalysisPhase
import com.xaesthetic.app.service.analysis.AnalysisQueueManager
import com.xaesthetic.app.service.analysis.PostCaptureAnalysisCoordinator
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
        photoStore: FakeLocalPhotoStore = FakeLocalPhotoStore(),
        fileStorage: FakePhotoFileStorage = FakePhotoFileStorage(),
        analysisCoordinator: PostCaptureAnalysisCoordinator = createFakeAnalysisCoordinator(photoStore),
        analysisQueueManager: AnalysisQueueManager = createFakeAnalysisQueueManager(photoStore),
        deviceGalleryExporter: FakeDeviceGalleryExporter = FakeDeviceGalleryExporter(),
    ) = AppViewModel(
        savedStateHandle = savedStateHandle,
        localPhotoStore = photoStore,
        photoFileStorage = fileStorage,
        analysisCoordinator = analysisCoordinator,
        dashboardProgressRepository = FakeDashboardProgressRepository(photoStore),
        analysisQueueManager = analysisQueueManager,
        apiKeyManager = object : com.xaesthetic.app.data.local.ApiKeyProvider {
            var key = "test_key"
            override fun getApiKey(): String = key
            override fun saveApiKey(key: String) { this.key = key }
        },
        deviceGalleryExporter = deviceGalleryExporter,
    )

    @Test
    fun onPhotoCaptured_persistsPathAndMetadataInSavedState() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = createViewModel(savedStateHandle)
        val metadata = CaptureMetadata(captureMode = "AUTO", aspectRatio = "3:4")

        viewModel.onPhotoCaptured("/cache/capture_test.jpg", metadata)

        assertEquals("/cache/capture_test.jpg", viewModel.capturedPhotoPath.value)
        assertEquals("AUTO", viewModel.pendingCaptureMetadata.value.captureMode)
        assertTrue(viewModel.reviewAnalysisState.value.pendingPhotoId != null)
        assertTrue(viewModel.reviewAnalysisState.value.phase is AnalysisPhase.Idle)
    }

    @Test
    fun onRetake_deletesTempFileAndClearsState() = runTest {
        val fileStorage = FakePhotoFileStorage()
        val viewModel = createViewModel(fileStorage = fileStorage)
        viewModel.onPhotoCaptured("/cache/capture_test.jpg", CaptureMetadata())

        viewModel.onRetake()
        advanceUntilIdle()

        assertNull(viewModel.capturedPhotoPath.value)
        assertTrue(fileStorage.deletedTempPaths.contains("/cache/capture_test.jpg"))
    }

    @Test
    fun analyzeNow_persistsPhotoAndPopulatesEvaluation() = runTest {
        val photoStore = FakeLocalPhotoStore()
        val fileStorage = FakePhotoFileStorage()
        val viewModel = createViewModel(photoStore = photoStore, fileStorage = fileStorage)
        val metadata = CaptureMetadata(captureMode = "AUTO")

        viewModel.onPhotoCaptured("/cache/capture_test.jpg", metadata)
        viewModel.analyzeNow("/cache/capture_test.jpg", metadata)
        advanceUntilIdle()

        assertTrue(viewModel.reviewAnalysisState.value.phase is AnalysisPhase.Success)
        assertEquals(82, viewModel.reviewAnalysisState.value.evaluation?.overallScore)
        assertTrue(viewModel.reviewAnalysisState.value.photoPersisted)
        assertEquals(1, photoStore.getAll().size)
        assertEquals(AnalysisStatus.SUCCESS, photoStore.getAll().first().evaluation?.analysisStatus)
    }

    @Test
    fun analyzeNow_persistFailure_setsReviewErrorState() = runTest {
        val viewModel = createViewModel(fileStorage = FakePhotoFileStorage(failOnPersist = true))
        val metadata = CaptureMetadata(captureMode = "AUTO")

        viewModel.onPhotoCaptured("/cache/capture_test.jpg", metadata)
        viewModel.analyzeNow("/cache/capture_test.jpg", metadata)
        advanceUntilIdle()

        val state = viewModel.reviewAnalysisState.value
        assertTrue(state.phase is AnalysisPhase.Error)
        assertFalse(state.isLoading)
        assertFalse(state.photoPersisted)
    }

    @Test
    fun analyzeNow_analysisFailure_setsReviewErrorState() = runTest {
        val photoStore = FakeLocalPhotoStore()
        val viewModel = createViewModel(
            photoStore = photoStore,
            analysisCoordinator = createFakeAnalysisCoordinator(photoStore, shouldFail = true),
        )
        val metadata = CaptureMetadata(captureMode = "AUTO")

        viewModel.onPhotoCaptured("/cache/capture_test.jpg", metadata)
        viewModel.analyzeNow("/cache/capture_test.jpg", metadata)
        advanceUntilIdle()

        val state = viewModel.reviewAnalysisState.value
        assertTrue(state.phase is AnalysisPhase.Error)
        assertFalse(state.isLoading)
        assertTrue(state.photoPersisted)
    }

    @Test
    fun retryReviewAnalysis_failure_setsReviewErrorState() = runTest {
        val photoStore = FakeLocalPhotoStore()
        val viewModel = createViewModel(
            photoStore = photoStore,
            analysisCoordinator = createFakeAnalysisCoordinator(photoStore, shouldFail = true),
        )
        val metadata = CaptureMetadata(captureMode = "AUTO")

        viewModel.onPhotoCaptured("/cache/capture_test.jpg", metadata)
        viewModel.analyzeNow("/cache/capture_test.jpg", metadata)
        advanceUntilIdle()
        assertTrue(viewModel.reviewAnalysisState.value.phase is AnalysisPhase.Error)

        viewModel.retryReviewAnalysis()
        advanceUntilIdle()

        val state = viewModel.reviewAnalysisState.value
        assertTrue(state.phase is AnalysisPhase.Error)
        assertFalse(state.isLoading)
        assertTrue(state.photoPersisted)
    }

    @Test
    fun saveAndAnalyzeLater_persistsPendingAndNavigatesToGallery() = runTest {
        val photoStore = FakeLocalPhotoStore()
        val fileStorage = FakePhotoFileStorage()
        val analysisQueue = createFakeAnalysisQueueManager(photoStore)
        val viewModel = createViewModel(
            photoStore = photoStore,
            fileStorage = fileStorage,
            analysisQueueManager = analysisQueue,
        )
        val metadata = CaptureMetadata(captureMode = "AUTO")

        viewModel.onPhotoCaptured("/cache/capture_test.jpg", metadata)
        viewModel.saveAndAnalyzeLater("/cache/capture_test.jpg", metadata)
        advanceUntilIdle()

        assertNull(viewModel.capturedPhotoPath.value)
        assertEquals(AppDestination.Gallery, viewModel.activeDestination.value)
        assertEquals(1, photoStore.getAll().size)
        assertEquals(AnalysisStatus.SUCCESS, photoStore.getAll().first().evaluation?.analysisStatus)
    }

    @Test
    fun loadPhotos_emptyStore_dashboardProgressIsEmpty() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertTrue(viewModel.dashboardProgress.value is DashboardProgressState.Empty)
    }

    @Test
    fun loadPhotos_withEvaluations_populatesDashboardMetrics() = runTest {
        val photoStore = FakeLocalPhotoStore()
        photoStore.save(
            CapturedPhoto(
                id = "p1",
                filePath = "/files/photos/p1.jpg",
                evaluation = PhotoEvaluation(
                    overallScore = 80,
                    lightingScore = 0.8f,
                    compositionScore = 0.7f,
                    subjectScore = 0.75f,
                    backgroundScore = 0.6f,
                    shortComment = "Tốt.",
                    analysisStatus = AnalysisStatus.SUCCESS,
                    createdAt = Instant.now(),
                    provider = "fake",
                ),
            ),
        )
        val viewModel = createViewModel(photoStore = photoStore)
        viewModel.loadPhotos()
        advanceUntilIdle()

        val state = viewModel.dashboardProgress.value
        assertTrue(state is DashboardProgressState.InsufficientData)
        assertEquals(8f, (state as DashboardProgressState.InsufficientData).metrics.overallAverage, 0.01f)
    }

    @Test
    fun loadPhotos_pendingEvaluation_notIncludedInDashboard() = runTest {
        val photoStore = FakeLocalPhotoStore()
        val viewModel = createViewModel(photoStore = photoStore)
        advanceUntilIdle()

        photoStore.save(
            CapturedPhoto(
                id = "p1",
                filePath = "/files/photos/p1.jpg",
                evaluation = PhotoEvaluation(analysisStatus = AnalysisStatus.PENDING),
            ),
        )
        viewModel.loadPhotos()
        advanceUntilIdle()

        assertTrue(viewModel.dashboardProgress.value is DashboardProgressState.Empty)
    }

    @Test
    fun exportPhotos_exportsOnlyNewPhotosAndMarksThemDownloaded() = runTest {
        val photoStore = FakeLocalPhotoStore(
            initialPhotos = listOf(
                CapturedPhoto(
                    id = "photo-new",
                    filePath = "/files/photos/photo-new.jpg",
                ),
                CapturedPhoto(
                    id = "photo-downloaded",
                    filePath = "/files/photos/photo-downloaded.jpg",
                    isDownloaded = true,
                ),
            ),
        )
        val exporter = FakeDeviceGalleryExporter()
        val viewModel = createViewModel(
            photoStore = photoStore,
            deviceGalleryExporter = exporter,
        )
        advanceUntilIdle()

        viewModel.exportPhotos(listOf("photo-new", "photo-downloaded"))
        advanceUntilIdle()
        val result = viewModel.galleryExportResults.first()

        assertEquals(listOf("photo-new"), exporter.exportedPhotoIds)
        assertTrue(photoStore.getAll().first { it.id == "photo-new" }.isDownloaded)
        assertEquals(1, result.exportedCount)
        assertEquals(1, result.alreadyDownloadedCount)
        assertEquals(0, result.failedCount)
    }

    @Test
    fun exportPhotos_whenExporterFails_doesNotMarkPhotoDownloaded() = runTest {
        val photoStore = FakeLocalPhotoStore(
            initialPhotos = listOf(
                CapturedPhoto(
                    id = "photo-failed",
                    filePath = "/files/photos/photo-failed.jpg",
                ),
            ),
        )
        val exporter = FakeDeviceGalleryExporter(
            failingPhotoIds = setOf("photo-failed"),
        )
        val viewModel = createViewModel(
            photoStore = photoStore,
            deviceGalleryExporter = exporter,
        )
        advanceUntilIdle()

        viewModel.exportPhotos(listOf("photo-failed"))
        advanceUntilIdle()
        val result = viewModel.galleryExportResults.first()

        assertFalse(photoStore.getAll().single().isDownloaded)
        assertEquals(0, result.exportedCount)
        assertEquals(1, result.failedCount)
    }

    @Test
    fun exportPhotos_whileBatchIsRunning_ignoresDuplicateRequest() = runTest {
        val photoStore = FakeLocalPhotoStore(
            initialPhotos = listOf(
                CapturedPhoto(
                    id = "photo-1",
                    filePath = "/files/photos/photo-1.jpg",
                ),
            ),
        )
        val exporter = FakeDeviceGalleryExporter()
        val viewModel = createViewModel(
            photoStore = photoStore,
            deviceGalleryExporter = exporter,
        )
        advanceUntilIdle()

        viewModel.exportPhotos(listOf("photo-1"))
        viewModel.exportPhotos(listOf("photo-1"))
        advanceUntilIdle()

        assertEquals(listOf("photo-1"), exporter.exportedPhotoIds)
    }

    @Test
    fun activeDestination_defaultsToProgress_andCanBeUpdated() {
        val viewModel = createViewModel()

        assertEquals(AppDestination.Progress, viewModel.activeDestination.value)

        viewModel.setDestination(AppDestination.Gallery)
        assertEquals(AppDestination.Gallery, viewModel.activeDestination.value)
    }

    @Test
    fun exitCamera_returnsToLastNonCameraDestination() {
        val viewModel = createViewModel()

        viewModel.setDestination(AppDestination.Gallery)
        viewModel.setDestination(AppDestination.Camera)
        assertEquals(AppDestination.Camera, viewModel.activeDestination.value)

        viewModel.exitCamera()
        assertEquals(AppDestination.Gallery, viewModel.activeDestination.value)
    }

    @Test
    fun handleSystemBack_fromCamera_navigatesToGallery() {
        val viewModel = createViewModel()

        viewModel.setDestination(AppDestination.Progress)
        viewModel.setDestination(AppDestination.Camera)

        assertTrue(viewModel.handleSystemBack())
        assertEquals(AppDestination.Gallery, viewModel.activeDestination.value)
    }

    @Test
    fun handleSystemBack_onGalleryMainTab_returnsFalseToExitApp() {
        val viewModel = createViewModel()

        viewModel.setDestination(AppDestination.Gallery)

        assertFalse(viewModel.handleSystemBack())
        assertEquals(AppDestination.Gallery, viewModel.activeDestination.value)
    }

    @Test
    fun handleSystemBack_onProgressMainTab_returnsFalseToExitApp() {
        val viewModel = createViewModel()

        assertFalse(viewModel.handleSystemBack())
        assertEquals(AppDestination.Progress, viewModel.activeDestination.value)
    }

    @Test
    fun handleSystemBack_fromGalleryDetail_closesDetail() {
        val viewModel = createViewModel()

        viewModel.setDestination(AppDestination.Gallery)
        viewModel.openGalleryDetail(2)

        assertTrue(viewModel.handleSystemBack())
        assertNull(viewModel.galleryDetailPhotoIndex.value)
    }

    @Test
    fun handleSystemBack_fromGallerySelectMode_exitsSelectMode() {
        val viewModel = createViewModel()

        viewModel.setDestination(AppDestination.Gallery)
        viewModel.enterGallerySelectMode()
        viewModel.addGalleryPhotoSelection("photo-1")

        assertTrue(viewModel.handleSystemBack())
        assertFalse(viewModel.gallerySelectMode.value)
        assertTrue(viewModel.gallerySelectedPhotoIds.value.isEmpty())
    }

    @Test
    fun handleSystemBack_fromReview_clearsCapture() = runTest {
        val fileStorage = FakePhotoFileStorage()
        val viewModel = createViewModel(fileStorage = fileStorage)
        viewModel.onPhotoCaptured("/cache/capture_test.jpg", CaptureMetadata())

        assertTrue(viewModel.handleSystemBack())
        advanceUntilIdle()

        assertNull(viewModel.capturedPhotoPath.value)
        assertTrue(fileStorage.deletedTempPaths.contains("/cache/capture_test.jpg"))
    }

    @Test
    fun onReviewBack_whenPhotoPersisted_doesNotDeleteTempFile() = runTest {
        val fileStorage = FakePhotoFileStorage()
        val viewModel = createViewModel(fileStorage = fileStorage)
        val metadata = CaptureMetadata(captureMode = "AUTO")

        viewModel.onPhotoCaptured("/cache/capture_test.jpg", metadata)
        viewModel.analyzeNow("/cache/capture_test.jpg", metadata)
        advanceUntilIdle()
        fileStorage.deletedTempPaths.clear()

        viewModel.onReviewBack()
        advanceUntilIdle()

        assertNull(viewModel.capturedPhotoPath.value)
        assertTrue(fileStorage.deletedTempPaths.isEmpty())
    }
}
