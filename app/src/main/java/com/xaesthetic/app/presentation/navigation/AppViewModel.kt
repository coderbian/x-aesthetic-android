package com.xaesthetic.app.presentation.navigation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow

class AppViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val capturedPhotoPath: StateFlow<String?> =
        savedStateHandle.getStateFlow(KEY_CAPTURED_PHOTO_PATH, null)

    fun onPhotoCaptured(path: String) {
        savedStateHandle[KEY_CAPTURED_PHOTO_PATH] = path
    }

    fun onRetake() {
        savedStateHandle[KEY_CAPTURED_PHOTO_PATH] = null
    }

    private companion object {
        const val KEY_CAPTURED_PHOTO_PATH = "captured_photo_path"
    }
}
