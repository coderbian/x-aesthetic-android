package com.xaesthetic.app.presentation.navigation

import androidx.lifecycle.SavedStateHandle
import com.xaesthetic.app.data.local.fake.FakeLocalPhotoStore
import com.xaesthetic.app.data.local.fake.FakePhotoFileStorage
import com.xaesthetic.app.domain.CaptureMetadata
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
    ) = AppViewModel(savedStateHandle, photoStore, fileStorage)

    @Test
    fun onPhotoCaptured_persistsPathAndMetadataInSavedState() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = createViewModel(savedStateHandle)
        val metadata = CaptureMetadata(captureMode = "AUTO", aspectRatio = "3:4")

        viewModel.onPhotoCaptured("/cache/capture_test.jpg", metadata)

        assertEquals("/cache/capture_test.jpg", viewModel.capturedPhotoPath.value)
        assertEquals("AUTO", viewModel.pendingCaptureMetadata.value.captureMode)
        assertEquals(
            "/cache/capture_test.jpg",
            savedStateHandle.get<String>("captured_photo_path"),
        )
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
    fun savePhoto_persistsToInternalStorageAndRoom() = runTest {
        val photoStore = FakeLocalPhotoStore()
        val fileStorage = FakePhotoFileStorage()
        val viewModel = createViewModel(photoStore = photoStore, fileStorage = fileStorage)
        val metadata = CaptureMetadata(captureMode = "PROFESSIONAL", lensZoom = "2")

        viewModel.savePhoto("/cache/capture_test.jpg", metadata)
        advanceUntilIdle()

        assertEquals(1, photoStore.getAll().size)
        val saved = photoStore.getAll().first()
        assertTrue(saved.filePath.startsWith("/files/photos/"))
        assertTrue(saved.thumbnailPath!!.startsWith("/files/photos/thumbnails/"))
        assertEquals("PROFESSIONAL", saved.metadata.captureMode)
        assertEquals("2", saved.metadata.lensZoom)
        assertTrue(fileStorage.deletedTempPaths.contains("/cache/capture_test.jpg"))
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
