package com.xaesthetic.app.presentation.navigation

import android.os.Build
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.xaesthetic.app.core.analysis.RuleFeedback
import com.xaesthetic.app.data.local.CaptureMetadataCodec
import com.xaesthetic.app.data.local.LocalPhotoStore
import com.xaesthetic.app.data.local.PhotoFileStorage
import com.xaesthetic.app.data.local.PhotoFileStorageImpl
import com.xaesthetic.app.data.local.RoomLocalPhotoStore
import com.xaesthetic.app.data.local.room.AppDatabase
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoEvaluation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant

class AppViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val localPhotoStore: LocalPhotoStore,
    private val photoFileStorage: PhotoFileStorage,
) : ViewModel() {

    val capturedPhotoPath: StateFlow<String?> =
        savedStateHandle.getStateFlow(KEY_CAPTURED_PHOTO_PATH, null)

    private val _pendingCaptureMetadata = MutableStateFlow(
        CaptureMetadataCodec.decode(savedStateHandle.get<String>(KEY_CAPTURE_METADATA)),
    )
    val pendingCaptureMetadata: StateFlow<CaptureMetadata> = _pendingCaptureMetadata.asStateFlow()

    val activeDestination: StateFlow<AppDestination> =
        savedStateHandle.getStateFlow(KEY_ACTIVE_DESTINATION, AppDestination.Progress)

    private val _isDetailActive = MutableStateFlow(false)
    val isDetailActive: StateFlow<Boolean> = _isDetailActive.asStateFlow()

    fun setDetailActive(active: Boolean) {
        _isDetailActive.value = active
    }

    private val _photos = MutableStateFlow<List<CapturedPhoto>>(emptyList())
    val photos: StateFlow<List<CapturedPhoto>> = _photos.asStateFlow()

    val streakCount: StateFlow<Int> = savedStateHandle.getStateFlow(KEY_STREAK_COUNT, 12)

    private val _overallScore = MutableStateFlow(7.2f)
    val overallScore = _overallScore.asStateFlow()

    private val _compositionScore = MutableStateFlow(0.64f)
    val compositionScore = _compositionScore.asStateFlow()

    private val _lightingScore = MutableStateFlow(0.85f)
    val lightingScore = _lightingScore.asStateFlow()

    private val _subjectScore = MutableStateFlow(0.75f)
    val subjectScore = _subjectScore.asStateFlow()

    private val _backgroundScore = MutableStateFlow(0.58f)
    val backgroundScore = _backgroundScore.asStateFlow()

    private val _overallTrend = MutableStateFlow(0f)
    val overallTrend = _overallTrend.asStateFlow()

    private val _compositionTrend = MutableStateFlow(0f)
    val compositionTrend = _compositionTrend.asStateFlow()

    private val _lightingTrend = MutableStateFlow(0f)
    val lightingTrend = _lightingTrend.asStateFlow()

    private val _subjectTrend = MutableStateFlow(0f)
    val subjectTrend = _subjectTrend.asStateFlow()

    private val _backgroundTrend = MutableStateFlow(0f)
    val backgroundTrend = _backgroundTrend.asStateFlow()

    init {
        viewModelScope.launch {
            photoFileStorage.cleanupAbandonedTempFiles()
        }
        loadPhotos()
    }

    fun loadPhotos() {
        viewModelScope.launch {
            val list = localPhotoStore.getAll()
            _photos.value = list
            updateMetrics(list)
        }
    }

    private fun updateMetrics(list: List<CapturedPhoto>) {
        if (list.isEmpty()) {
            _overallScore.value = 7.2f
            _compositionScore.value = 0.64f
            _lightingScore.value = 0.85f
            _subjectScore.value = 0.75f
            _backgroundScore.value = 0.58f
            return
        }

        var totalOverall = 0f
        var totalComposition = 0f
        var totalLighting = 0f
        var totalSubject = 0f
        var totalBackground = 0f
        var count = 0

        list.forEach { photo ->
            photo.evaluation?.let { eval ->
                totalOverall += (eval.overallScore ?: 0) / 10f
                totalComposition += eval.metrics["composition"] ?: 0f
                totalLighting += eval.metrics["lighting"] ?: 0f
                totalSubject += eval.metrics["subject"] ?: 0f
                totalBackground += eval.metrics["background"] ?: 0f
                count++
            }
        }

        if (count > 0) {
            _overallScore.value = totalOverall / count
            _compositionScore.value = totalComposition / count
            _lightingScore.value = totalLighting / count
            _subjectScore.value = totalSubject / count
            _backgroundScore.value = totalBackground / count
        } else {
            _overallScore.value = 7.2f
            _compositionScore.value = 0.64f
            _lightingScore.value = 0.85f
            _subjectScore.value = 0.75f
            _backgroundScore.value = 0.58f
        }

        if (list.size < 2) {
            _overallTrend.value = 0f
            _compositionTrend.value = 0f
            _lightingTrend.value = 0f
            _subjectTrend.value = 0f
            _backgroundTrend.value = 0f
            return
        }

        val sortedList = list.sortedByDescending { it.createdAt }
        val latest = sortedList.first()
        val older = sortedList.drop(1)

        latest.evaluation?.let { latestEval ->
            var olderOverallSum = 0f
            var olderCompSum = 0f
            var olderLightSum = 0f
            var olderSubjSum = 0f
            var olderBgSum = 0f
            var olderCount = 0

            older.forEach { photo ->
                photo.evaluation?.let { eval ->
                    olderOverallSum += (eval.overallScore ?: 0) / 10f
                    olderCompSum += eval.metrics["composition"] ?: 0f
                    olderLightSum += eval.metrics["lighting"] ?: 0f
                    olderSubjSum += eval.metrics["subject"] ?: 0f
                    olderBgSum += eval.metrics["background"] ?: 0f
                    olderCount++
                }
            }

            if (olderCount > 0) {
                val olderOverallAvg = olderOverallSum / olderCount
                val olderCompAvg = olderCompSum / olderCount
                val olderLightAvg = olderLightSum / olderCount
                val olderSubjAvg = olderSubjSum / olderCount
                val olderBgAvg = olderBgSum / olderCount

                _overallTrend.value = ((latestEval.overallScore ?: 0) / 10f) - olderOverallAvg
                _compositionTrend.value = (latestEval.metrics["composition"] ?: 0f) - olderCompAvg
                _lightingTrend.value = (latestEval.metrics["lighting"] ?: 0f) - olderLightAvg
                _subjectTrend.value = (latestEval.metrics["subject"] ?: 0f) - olderSubjAvg
                _backgroundTrend.value = (latestEval.metrics["background"] ?: 0f) - olderBgAvg
            }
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

    fun onPhotoCaptured(path: String, metadata: CaptureMetadata) {
        savedStateHandle[KEY_CAPTURED_PHOTO_PATH] = path
        savedStateHandle[KEY_CAPTURE_METADATA] = CaptureMetadataCodec.encode(metadata)
        _pendingCaptureMetadata.value = metadata
    }

    fun onRetake() {
        viewModelScope.launch {
            capturedPhotoPath.value?.let { photoFileStorage.deleteTempFile(it) }
            clearPendingCapture()
        }
    }

    fun savePhoto(path: String, metadata: CaptureMetadata) {
        viewModelScope.launch {
            try {
                val photoId = photoFileStorage.generatePhotoId()
                val persisted = photoFileStorage.persistCapturedPhoto(path, photoId)

                val enrichedMetadata = metadata.copy(
                    capturedAt = Instant.now(),
                    deviceModel = Build.MODEL,
                )

                val mockEvaluation = PhotoEvaluation(
                    overallScore = (70..95).random(),
                    summary = "Ảnh mới chụp từ X-Aesthetic. Bố cục tốt và ánh sáng hài hòa.",
                    feedback = listOf(
                        RuleFeedback(
                            source = "CompositionRule",
                            title = "Quy tắc bố cục",
                            message = "Chủ thể được sắp xếp hợp lý tạo điểm nhấn thu hút.",
                            scoreImpact = 0.4f,
                            tags = listOf("Composition"),
                        ),
                    ),
                    metrics = mapOf(
                        "composition" to 0.78f,
                        "lighting" to 0.75f,
                        "subject" to 0.80f,
                        "background" to 0.82f,
                    ),
                    analyzer = "auto_diagnostic",
                )

                val newPhoto = CapturedPhoto(
                    id = persisted.photoId,
                    filePath = persisted.filePath,
                    thumbnailPath = persisted.thumbnailPath,
                    createdAt = Instant.now(),
                    metadata = enrichedMetadata,
                    evaluation = mockEvaluation,
                    isFavorite = false,
                    source = "camera",
                )

                localPhotoStore.save(newPhoto)
                photoFileStorage.deleteTempFile(path)
                loadPhotos()
                clearPendingCapture()
                savedStateHandle[KEY_ACTIVE_DESTINATION] = AppDestination.Gallery
            } catch (e: Exception) {
                e.printStackTrace()
            }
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
                photoFileStorage.deletePhotoFiles(id)
                localPhotoStore.delete(id)
            }
            loadPhotos()
        }
    }

    private fun clearPendingCapture() {
        savedStateHandle[KEY_CAPTURED_PHOTO_PATH] = null
        savedStateHandle[KEY_CAPTURE_METADATA] = null
        _pendingCaptureMetadata.value = CaptureMetadata()
    }

    companion object {
        private const val KEY_CAPTURED_PHOTO_PATH = "captured_photo_path"
        private const val KEY_CAPTURE_METADATA = "captured_metadata"
        private const val KEY_ACTIVE_DESTINATION = "active_destination"
        private const val KEY_LAST_NON_CAMERA_DESTINATION = "last_non_camera_destination"
        private const val KEY_STREAK_COUNT = "streak_count"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val savedStateHandle = createSavedStateHandle()
                val application = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val localPhotoStore: LocalPhotoStore = RoomLocalPhotoStore(
                    AppDatabase.getInstance(application),
                )
                val photoFileStorage: PhotoFileStorage = PhotoFileStorageImpl(application)
                AppViewModel(savedStateHandle, localPhotoStore, photoFileStorage)
            }
        }
    }
}
