package com.xaesthetic.app.presentation.navigation

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

import com.xaesthetic.app.data.local.LocalPhotoStore
import com.xaesthetic.app.domain.CapturedPhoto

class AppViewModelTest {
    private class FakeLocalPhotoStore : LocalPhotoStore {
        private val photos = mutableListOf<CapturedPhoto>()
        override suspend fun save(photo: CapturedPhoto): CapturedPhoto {
            photos.add(photo)
            return photo
        }
        override suspend fun getAll(): List<CapturedPhoto> = photos
        override suspend fun delete(id: String) {
            photos.removeAll { it.id == id }
        }
    }

    @Test
    fun onPhotoCaptured_persistsPathInSavedState() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = AppViewModel(savedStateHandle, FakeLocalPhotoStore())

        viewModel.onPhotoCaptured("/cache/capture_test.jpg")

        assertEquals("/cache/capture_test.jpg", viewModel.capturedPhotoPath.value)
        assertEquals(
            "/cache/capture_test.jpg",
            savedStateHandle.get<String>("captured_photo_path"),
        )
    }

    @Test
    fun onRetake_clearsCapturedPath() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = AppViewModel(savedStateHandle, FakeLocalPhotoStore())

        viewModel.onPhotoCaptured("/cache/capture_test.jpg")
        viewModel.onRetake()

        assertNull(viewModel.capturedPhotoPath.value)
        assertNull(savedStateHandle.get<String>("captured_photo_path"))
    }

    @Test
    fun activeDestination_defaultsToProgress_andCanBeUpdated() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = AppViewModel(savedStateHandle, FakeLocalPhotoStore())

        assertEquals(AppDestination.Progress, viewModel.activeDestination.value)

        viewModel.setDestination(AppDestination.Gallery)
        assertEquals(AppDestination.Gallery, viewModel.activeDestination.value)
        assertEquals(AppDestination.Gallery, savedStateHandle.get<AppDestination>("active_destination"))
    }

    @Test
    fun exitCamera_returnsToLastNonCameraDestination() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = AppViewModel(savedStateHandle, FakeLocalPhotoStore())

        // Set to Gallery then open Camera
        viewModel.setDestination(AppDestination.Gallery)
        viewModel.setDestination(AppDestination.Camera)
        assertEquals(AppDestination.Camera, viewModel.activeDestination.value)

        // Exit should go back to Gallery
        viewModel.exitCamera()
        assertEquals(AppDestination.Gallery, viewModel.activeDestination.value)
    }
}
