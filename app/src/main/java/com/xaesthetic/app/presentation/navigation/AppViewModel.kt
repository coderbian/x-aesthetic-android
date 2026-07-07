package com.xaesthetic.app.presentation.navigation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.xaesthetic.app.core.analysis.RuleFeedback
import com.xaesthetic.app.data.local.LocalPhotoStore
import com.xaesthetic.app.data.local.LocalPhotoStoreImpl
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoEvaluation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.Instant
import java.util.UUID

class AppViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val localPhotoStore: LocalPhotoStore,
) : ViewModel() {

    val capturedPhotoPath: StateFlow<String?> =
        savedStateHandle.getStateFlow(KEY_CAPTURED_PHOTO_PATH, null)

    val activeDestination: StateFlow<AppDestination> =
        savedStateHandle.getStateFlow(KEY_ACTIVE_DESTINATION, AppDestination.Progress)

    private val _isDetailActive = MutableStateFlow(false)
    val isDetailActive: StateFlow<Boolean> = _isDetailActive.asStateFlow()

    fun setDetailActive(active: Boolean) {
        _isDetailActive.value = active
    }

    private val _photos = MutableStateFlow<List<CapturedPhoto>>(emptyList())
    val photos: StateFlow<List<CapturedPhoto>> = _photos.asStateFlow()

    fun loadPhotos() {
        viewModelScope.launch {
            _photos.value = localPhotoStore.getAll()
        }
    }

    fun setDestination(destination: AppDestination) {
        if (destination != AppDestination.Camera) {
            savedStateHandle[KEY_LAST_NON_CAMERA_DESTINATION] = destination
        }
        savedStateHandle[KEY_ACTIVE_DESTINATION] = destination
    }

    fun exitCamera() {
        val lastDest = savedStateHandle.get<AppDestination>(KEY_LAST_NON_CAMERA_DESTINATION) ?: AppDestination.Progress
        savedStateHandle[KEY_ACTIVE_DESTINATION] = lastDest
    }

    fun onPhotoCaptured(path: String) {
        savedStateHandle[KEY_CAPTURED_PHOTO_PATH] = path
    }

    fun onRetake() {
        savedStateHandle[KEY_CAPTURED_PHOTO_PATH] = null
    }

    fun savePhoto(path: String, metadata: CaptureMetadata) {
        viewModelScope.launch {
            val id = UUID.randomUUID().toString()

            val mockEvaluation = PhotoEvaluation(
                overallScore = (70..95).random(),
                summary = "Ảnh mới chụp từ X-Aesthetic. Bố cục tốt và ánh sáng hài hòa.",
                feedback = listOf(
                    RuleFeedback(
                        source = "CompositionRule",
                        title = "Quy tắc bố cục",
                        message = "Chủ thể được sắp xếp hợp lý tạo điểm nhấn thu hút.",
                        scoreImpact = 0.4f,
                        tags = listOf("Composition")
                    )
                ),
                metrics = mapOf(
                    "composition" to 0.78f,
                    "lighting" to 0.75f,
                    "subject" to 0.80f,
                    "background" to 0.82f
                ),
                analyzer = "auto_diagnostic"
            )

            val newPhoto = CapturedPhoto(
                id = id,
                filePath = path,
                createdAt = Instant.now(),
                metadata = metadata.copy(capturedAt = Instant.now()),
                evaluation = mockEvaluation,
                isFavorite = false
            )

            localPhotoStore.save(newPhoto)
            loadPhotos()
            savedStateHandle[KEY_CAPTURED_PHOTO_PATH] = null
            savedStateHandle[KEY_ACTIVE_DESTINATION] = AppDestination.Gallery
        }
    }

    fun toggleFavorite(photoId: String) {
        toggleFavoritePhotos(listOf(photoId))
    }

    fun deletePhoto(photoId: String) {
        deletePhotos(listOf(photoId))
    }

    fun toggleFavoritePhotos(photoIds: List<String>) {
        viewModelScope.launch {
            photoIds.forEach { id ->
                val photo = _photos.value.find { it.id == id } ?: return@forEach
                val updated = photo.copy(isFavorite = !photo.isFavorite)
                localPhotoStore.save(updated)
            }
            loadPhotos()
        }
    }

    fun deletePhotos(photoIds: List<String>) {
        viewModelScope.launch {
            photoIds.forEach { id ->
                val photo = _photos.value.find { it.id == id } ?: return@forEach
                if (!photo.filePath.startsWith("http")) {
                    try {
                        val file = File(photo.filePath)
                        if (file.exists()) {
                            file.delete()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                localPhotoStore.delete(id)
            }
            loadPhotos()
        }
    }

    companion object {
        private const val KEY_CAPTURED_PHOTO_PATH = "captured_photo_path"
        private const val KEY_ACTIVE_DESTINATION = "active_destination"
        private const val KEY_LAST_NON_CAMERA_DESTINATION = "last_non_camera_destination"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val savedStateHandle = createSavedStateHandle()
                val application = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val localPhotoStore = LocalPhotoStoreImpl(application)
                AppViewModel(savedStateHandle, localPhotoStore)
            }
        }
    }
}
