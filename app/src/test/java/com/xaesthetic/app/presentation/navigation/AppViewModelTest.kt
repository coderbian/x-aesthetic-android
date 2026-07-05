package com.xaesthetic.app.presentation.navigation

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppViewModelTest {
    @Test
    fun onPhotoCaptured_persistsPathInSavedState() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = AppViewModel(savedStateHandle)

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
        val viewModel = AppViewModel(savedStateHandle)

        viewModel.onPhotoCaptured("/cache/capture_test.jpg")
        viewModel.onRetake()

        assertNull(viewModel.capturedPhotoPath.value)
        assertNull(savedStateHandle.get<String>("captured_photo_path"))
    }
}
