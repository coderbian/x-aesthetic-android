package com.xaesthetic.app.presentation.navigation

import androidx.lifecycle.SavedStateHandle
import com.xaesthetic.app.data.local.fake.FakeLocalPhotoStore
import com.xaesthetic.app.data.local.fake.FakePhotoFileStorage
import com.xaesthetic.app.data.local.fake.createFakeAnalysisCoordinator
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.service.analysis.AnalysisPhase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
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
    ) = AppViewModel(
        savedStateHandle = savedStateHandle,
        localPhotoStore = photoStore,
        photoFileStorage = fileStorage,
        analysisCoordinator = createFakeAnalysisCoordinator(photoStore),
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
    fun startReviewAnalysis_populatesEvaluationOnSuccess() = runTest {
        val viewModel = createViewModel()
        viewModel.onPhotoCaptured("/cache/capture_test.jpg", CaptureMetadata(captureMode = "AUTO"))

        viewModel.startReviewAnalysis()
        advanceUntilIdle()

        assertTrue(viewModel.reviewAnalysisState.value.phase is AnalysisPhase.Success)
        assertEquals(82, viewModel.reviewAnalysisState.value.evaluation?.overallScore)
        assertTrue(viewModel.reviewAnalysisState.value.canSave)
    }

    @Test
    fun savePhoto_persistsToInternalStorageAndRoom() = runTest {
        val photoStore = FakeLocalPhotoStore()
        val fileStorage = FakePhotoFileStorage()
        val viewModel = createViewModel(photoStore = photoStore, fileStorage = fileStorage)
        val metadata = CaptureMetadata(captureMode = "PROFESSIONAL", lensZoom = "2")

        viewModel.onPhotoCaptured("/cache/capture_test.jpg", metadata)
        viewModel.startReviewAnalysis()
        advanceUntilIdle()
        viewModel.savePhoto("/cache/capture_test.jpg", metadata)
        advanceUntilIdle()

        assertEquals(1, photoStore.getAll().size)
        val saved = photoStore.getAll().first()
        assertTrue(saved.filePath.startsWith("/files/photos/"))
        assertEquals(82, saved.evaluation?.overallScore)
        assertEquals("fake", saved.evaluation?.provider)
        assertEquals(AppDestination.Gallery, viewModel.activeDestination.value)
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
}
