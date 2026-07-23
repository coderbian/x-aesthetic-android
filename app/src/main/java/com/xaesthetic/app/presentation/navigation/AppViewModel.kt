package com.xaesthetic.app.presentation.navigation

import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.xaesthetic.app.data.local.CaptureMetadataCodec
import com.xaesthetic.app.data.local.DeviceGalleryExporter
import com.xaesthetic.app.data.local.LocalPhotoStore
import com.xaesthetic.app.data.local.MediaStoreDeviceGalleryExporter
import com.xaesthetic.app.data.local.PhotoFileStorage
import com.xaesthetic.app.data.local.PhotoFileStorageImpl
import com.xaesthetic.app.data.local.RoomDashboardProgressRepository
import com.xaesthetic.app.data.local.RoomAnalysisJobRepository
import com.xaesthetic.app.data.local.RoomLocalPhotoStore
import com.xaesthetic.app.data.local.room.AppDatabase
import com.xaesthetic.app.domain.AnalysisStatus
import com.xaesthetic.app.domain.DashboardProgressRepository
import com.xaesthetic.app.domain.DashboardProgressState
import com.xaesthetic.app.data.local.ApiKeyManager
import com.xaesthetic.app.data.local.ApiKeyProvider
import com.xaesthetic.app.data.remote.GeminiClient
import com.xaesthetic.app.data.remote.RemotePostCaptureAnalysisDataSourceImpl
import com.xaesthetic.app.data.remote.PhotoAnalysisRepositoryImpl
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoEvaluation
import com.xaesthetic.app.presentation.review.ReviewAnalysisUiState
import com.xaesthetic.app.service.analysis.AnalysisPhase
import com.xaesthetic.app.service.analysis.AnalysisQueueManager
import com.xaesthetic.app.service.analysis.PostCaptureAnalysisCoordinator
import com.xaesthetic.app.service.image.ImagePreprocessorImpl
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant

data class GalleryExportResult(
    val exportedCount: Int,
    val alreadyDownloadedCount: Int,
    val failedCount: Int,
)

class AppViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val localPhotoStore: LocalPhotoStore,
    private val photoFileStorage: PhotoFileStorage,
    private val analysisCoordinator: PostCaptureAnalysisCoordinator,
    private val dashboardProgressRepository: DashboardProgressRepository,
    private val analysisQueueManager: AnalysisQueueManager,
    private val apiKeyManager: ApiKeyProvider,
    private val deviceGalleryExporter: DeviceGalleryExporter,
) : ViewModel() {

    val capturedPhotoPath: StateFlow<String?> =
        savedStateHandle.getStateFlow(KEY_CAPTURED_PHOTO_PATH, null)

    private val _pendingCaptureMetadata = MutableStateFlow(
        CaptureMetadataCodec.decode(savedStateHandle.get<String>(KEY_CAPTURE_METADATA)),
    )
    val pendingCaptureMetadata: StateFlow<CaptureMetadata> = _pendingCaptureMetadata.asStateFlow()

    private val _reviewAnalysisState = MutableStateFlow(ReviewAnalysisUiState())
    val reviewAnalysisState: StateFlow<ReviewAnalysisUiState> = _reviewAnalysisState.asStateFlow()

    private var analysisJob: Job? = null
    private var galleryExportJob: Job? = null

    val activeDestination: StateFlow<AppDestination> =
        savedStateHandle.getStateFlow(KEY_ACTIVE_DESTINATION, AppDestination.Progress)

    private val _galleryDetailPhotoIndex = MutableStateFlow<Int?>(null)
    val galleryDetailPhotoIndex: StateFlow<Int?> = _galleryDetailPhotoIndex.asStateFlow()

    private val _gallerySelectMode = MutableStateFlow(false)
    val gallerySelectMode: StateFlow<Boolean> = _gallerySelectMode.asStateFlow()

    private val _gallerySelectedPhotoIds = MutableStateFlow<Set<String>>(emptySet())
    val gallerySelectedPhotoIds: StateFlow<Set<String>> = _gallerySelectedPhotoIds.asStateFlow()

    private val galleryExportResultChannel = Channel<GalleryExportResult>(Channel.BUFFERED)
    val galleryExportResults = galleryExportResultChannel.receiveAsFlow()

    private val _deletedPhotos = MutableStateFlow<List<CapturedPhoto>>(emptyList())
    val deletedPhotos: StateFlow<List<CapturedPhoto>> = _deletedPhotos.asStateFlow()

    private val _activeTargetStyle = MutableStateFlow<String?>(null)
    val activeTargetStyle: StateFlow<String?> = _activeTargetStyle.asStateFlow()

    private val _importMode = MutableStateFlow(false)
    val importMode: StateFlow<Boolean> = _importMode.asStateFlow()

    private val _trashDetailPhotoIndex = MutableStateFlow<Int?>(null)
    val trashDetailPhotoIndex: StateFlow<Int?> = _trashDetailPhotoIndex.asStateFlow()

    val isDetailActive: StateFlow<Boolean> =
        kotlinx.coroutines.flow.combine(galleryDetailPhotoIndex, trashDetailPhotoIndex) { galleryIndex, trashIndex ->
            galleryIndex != null || trashIndex != null
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun openGalleryDetail(photoIndex: Int) {
        _galleryDetailPhotoIndex.value = photoIndex
    }

    fun closeGalleryDetail() {
        _galleryDetailPhotoIndex.value = null
    }

    fun openTrashDetail(photoIndex: Int) {
        _trashDetailPhotoIndex.value = photoIndex
    }

    fun closeTrashDetail() {
        _trashDetailPhotoIndex.value = null
    }

    fun setActiveTargetStyle(style: String?) {
        _activeTargetStyle.value = style
    }

    fun updatePhotoTargetStyle(photoId: String, style: String?) {
        viewModelScope.launch {
            val photo = _photos.value.find { it.id == photoId } ?: return@launch
            val updated = photo.copy(targetStyle = style)
            localPhotoStore.save(updated)
            loadPhotos()
        }
    }

    fun enterGallerySelectMode() {
        _gallerySelectMode.value = true
    }

    fun exitGallerySelectMode() {
        _gallerySelectMode.value = false
        clearGallerySelection()
    }

    fun toggleGalleryPhotoSelection(photoId: String) {
        val current = _gallerySelectedPhotoIds.value
        _gallerySelectedPhotoIds.value = if (photoId in current) current - photoId else current + photoId
    }

    fun addGalleryPhotoSelection(photoId: String) {
        _gallerySelectedPhotoIds.value = _gallerySelectedPhotoIds.value + photoId
    }

    fun selectAllGalleryPhotos(photoIds: Collection<String>) {
        _gallerySelectedPhotoIds.value = photoIds.toSet()
    }

    fun clearGallerySelection() {
        _gallerySelectedPhotoIds.value = emptySet()
    }

    fun toggleGallerySectionSelection(photoIds: Collection<String>) {
        val ids = photoIds.toSet()
        if (ids.isEmpty()) return
        val current = _gallerySelectedPhotoIds.value
        val allSelected = ids.all { it in current }
        _gallerySelectedPhotoIds.value = if (allSelected) current - ids else current + ids
    }

    private val _photos = MutableStateFlow<List<CapturedPhoto>>(emptyList())
    val photos: StateFlow<List<CapturedPhoto>> = _photos.asStateFlow()

    private val _dashboardProgress = MutableStateFlow<DashboardProgressState>(DashboardProgressState.Empty)
    val dashboardProgress: StateFlow<DashboardProgressState> = _dashboardProgress.asStateFlow()

    init {
        viewModelScope.launch {
            photoFileStorage.cleanupAbandonedTempFiles()
            loadPhotos()
            resumePendingAnalyses()
        }
    }

    fun loadPhotos() {
        viewModelScope.launch {
            val list = localPhotoStore.getAll()
            _photos.value = list
            val deleted = localPhotoStore.getDeleted()
            _deletedPhotos.value = deleted
            _dashboardProgress.value = dashboardProgressRepository.getProgress()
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

    fun onCameraBack() {
        savedStateHandle[KEY_ACTIVE_DESTINATION] = AppDestination.Gallery
    }

    /**
     * @return true if the back event was consumed in-app; false if the activity should finish.
     */
    fun handleSystemBack(): Boolean {
        if (capturedPhotoPath.value != null) {
            onReviewBack()
            return true
        }
        if (_galleryDetailPhotoIndex.value != null) {
            closeGalleryDetail()
            return true
        }
        if (_trashDetailPhotoIndex.value != null) {
            closeTrashDetail()
            return true
        }
        if (_gallerySelectMode.value) {
            exitGallerySelectMode()
            return true
        }
        return when (activeDestination.value) {
            AppDestination.Camera -> {
                onCameraBack()
                true
            }
            AppDestination.Trash -> {
                setDestination(AppDestination.Gallery)
                true
            }
            AppDestination.Gallery,
            AppDestination.Progress -> false
        }
    }

    fun onReviewBack() {
        analysisJob?.cancel()
        if (_importMode.value) {
            discardImportedPhoto()
            return
        }
        viewModelScope.launch {
            if (!_reviewAnalysisState.value.photoPersisted) {
                capturedPhotoPath.value?.let { photoFileStorage.deleteTempFile(it) }
            }
            clearPendingCapture()
            _reviewAnalysisState.value = ReviewAnalysisUiState()
        }
    }

    fun importPhotoFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val tempPath = photoFileStorage.copyUriToTempFile(context, uri)
                onPhotoImported(tempPath)
            } catch (e: Exception) {
                android.widget.Toast.makeText(context, "Lỗi nhập ảnh: ${e.localizedMessage}", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun onPhotoImported(tempPath: String) {
        _importMode.value = true
        val emptyMetadata = CaptureMetadata()
        onPhotoCaptured(tempPath, emptyMetadata)
        analyzeNow(tempPath, emptyMetadata)
    }

    fun onPhotoCaptured(path: String, metadata: CaptureMetadata) {
        val photoId = photoFileStorage.generatePhotoId()
        savedStateHandle[KEY_CAPTURED_PHOTO_PATH] = path
        savedStateHandle[KEY_CAPTURE_METADATA] = CaptureMetadataCodec.encode(metadata)
        savedStateHandle[KEY_PENDING_PHOTO_ID] = photoId
        _pendingCaptureMetadata.value = metadata
        _reviewAnalysisState.value = ReviewAnalysisUiState(
            phase = AnalysisPhase.Idle,
            evaluation = null,
            pendingPhotoId = photoId,
            photoPersisted = false,
        )
    }

    fun analyzeNow(path: String, metadata: CaptureMetadata) {
        val photoId = _reviewAnalysisState.value.pendingPhotoId
            ?: savedStateHandle.get<String>(KEY_PENDING_PHOTO_ID)
            ?: return
        if (!_reviewAnalysisState.value.canAnalyzeNow) return

        analysisJob?.cancel()
        analysisJob = viewModelScope.launch {
            try {
                val persisted = photoFileStorage.persistCapturedPhoto(path, photoId)
                val enrichedMetadata = enrichMetadata(metadata)
                val basePhoto = CapturedPhoto(
                    id = persisted.photoId,
                    filePath = persisted.filePath,
                    thumbnailPath = persisted.thumbnailPath,
                    createdAt = Instant.now(),
                    metadata = enrichedMetadata,
                    evaluation = PhotoEvaluation(analysisStatus = AnalysisStatus.ANALYZING),
                    isFavorite = false,
                    targetStyle = enrichedMetadata.targetStyle ?: _activeTargetStyle.value,
                    source = if (_importMode.value) "import" else "camera",
                )
                localPhotoStore.save(basePhoto)
                photoFileStorage.deleteTempFile(path)
                _reviewAnalysisState.value = ReviewAnalysisUiState(
                    phase = AnalysisPhase.Preprocessing,
                    evaluation = null,
                    pendingPhotoId = photoId,
                    photoPersisted = true,
                )

                val evaluation = analysisCoordinator.analyzeWithPhases(basePhoto) { phase ->
                    _reviewAnalysisState.value = when (phase) {
                        is AnalysisPhase.Success -> ReviewAnalysisUiState(
                            phase = phase,
                            evaluation = phase.evaluation,
                            pendingPhotoId = photoId,
                            photoPersisted = true,
                        )
                        is AnalysisPhase.Error -> ReviewAnalysisUiState(
                            phase = phase,
                            evaluation = null,
                            pendingPhotoId = photoId,
                            photoPersisted = true,
                        )
                        else -> ReviewAnalysisUiState(
                            phase = phase,
                            evaluation = null,
                            pendingPhotoId = photoId,
                            photoPersisted = true,
                        )
                    }
                }
                localPhotoStore.save(basePhoto.copy(evaluation = evaluation))
                loadPhotos()
                _reviewAnalysisState.value = ReviewAnalysisUiState(
                    phase = AnalysisPhase.Success(evaluation),
                    evaluation = evaluation,
                    pendingPhotoId = photoId,
                    photoPersisted = true,
                )
            } catch (e: Exception) {
                loadPhotos()
                setReviewAnalysisError(
                    photoId = photoId,
                    message = reviewErrorMessage(e, "Không thể phân tích ảnh. Vui lòng thử lại."),
                )
            }
        }
    }

    fun retryReviewAnalysis() {
        val photoId = _reviewAnalysisState.value.pendingPhotoId ?: return
        val photo = _photos.value.find { it.id == photoId }
            ?: return

        _reviewAnalysisState.value = _reviewAnalysisState.value.copy(
            phase = AnalysisPhase.Retrying,
            evaluation = null,
        )

        analysisJob?.cancel()
        analysisJob = viewModelScope.launch {
            try {
                val evaluation = analysisCoordinator.analyzeWithPhases(photo) { phase ->
                    _reviewAnalysisState.value = when (phase) {
                        is AnalysisPhase.Success -> ReviewAnalysisUiState(
                            phase = phase,
                            evaluation = phase.evaluation,
                            pendingPhotoId = photoId,
                            photoPersisted = true,
                        )
                        is AnalysisPhase.Error -> ReviewAnalysisUiState(
                            phase = phase,
                            evaluation = null,
                            pendingPhotoId = photoId,
                            photoPersisted = true,
                        )
                        else -> ReviewAnalysisUiState(
                            phase = phase,
                            evaluation = null,
                            pendingPhotoId = photoId,
                            photoPersisted = true,
                        )
                    }
                }
                localPhotoStore.save(photo.copy(evaluation = evaluation))
                loadPhotos()
                _reviewAnalysisState.value = ReviewAnalysisUiState(
                    phase = AnalysisPhase.Success(evaluation),
                    evaluation = evaluation,
                    pendingPhotoId = photoId,
                    photoPersisted = true,
                )
            } catch (e: Exception) {
                loadPhotos()
                setReviewAnalysisError(
                    photoId = photoId,
                    message = reviewErrorMessage(e, "Phân tích thất bại. Vui lòng thử lại."),
                    photoPersisted = true,
                )
            }
        }
    }

    fun saveAndAnalyzeLater(path: String, metadata: CaptureMetadata) {
        val photoId = _reviewAnalysisState.value.pendingPhotoId
            ?: savedStateHandle.get<String>(KEY_PENDING_PHOTO_ID)
            ?: return
        if (!_reviewAnalysisState.value.canSaveAndAnalyzeLater) return

        viewModelScope.launch {
            try {
                val persisted = photoFileStorage.persistCapturedPhoto(path, photoId)
                val enrichedMetadata = enrichMetadata(metadata)
                val photo = CapturedPhoto(
                    id = persisted.photoId,
                    filePath = persisted.filePath,
                    thumbnailPath = persisted.thumbnailPath,
                    createdAt = Instant.now(),
                    metadata = enrichedMetadata,
                    evaluation = PhotoEvaluation(analysisStatus = AnalysisStatus.PENDING),
                    isFavorite = false,
                    targetStyle = enrichedMetadata.targetStyle ?: _activeTargetStyle.value,
                    source = if (_importMode.value) "import" else "camera",
                )
                localPhotoStore.save(photo)
                photoFileStorage.deleteTempFile(path)
                analysisQueueManager.enqueue(photoId) { loadPhotos() }
                clearPendingCapture()
                _reviewAnalysisState.value = ReviewAnalysisUiState()
                savedStateHandle[KEY_ACTIVE_DESTINATION] = AppDestination.Gallery
                loadPhotos()
            } catch (e: Exception) {
                setReviewAnalysisError(
                    photoId = photoId,
                    message = reviewErrorMessage(e, "Không thể lưu ảnh. Vui lòng thử lại."),
                    photoPersisted = false,
                )
            }
        }
    }

    fun discardImportedPhoto() {
        val photoId = _reviewAnalysisState.value.pendingPhotoId ?: return
        analysisJob?.cancel()
        viewModelScope.launch {
            photoFileStorage.deletePhotoFiles(photoId)
            localPhotoStore.deletePermanently(photoId)
            capturedPhotoPath.value?.let { photoFileStorage.deleteTempFile(it) }
            clearPendingCapture()
            _reviewAnalysisState.value = ReviewAnalysisUiState()
            savedStateHandle[KEY_ACTIVE_DESTINATION] = AppDestination.Gallery
            loadPhotos()
        }
    }

    fun finishReview() {
        clearPendingCapture()
        _reviewAnalysisState.value = ReviewAnalysisUiState()
        savedStateHandle[KEY_ACTIVE_DESTINATION] = AppDestination.Gallery
    }

    fun onRetake() {
        analysisJob?.cancel()
        viewModelScope.launch {
            capturedPhotoPath.value?.let { photoFileStorage.deleteTempFile(it) }
            clearPendingCapture()
            _reviewAnalysisState.value = ReviewAnalysisUiState()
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

    fun exportPhotos(photoIds: List<String>) {
        val requestedIds = photoIds.distinct()
        if (requestedIds.isEmpty() || galleryExportJob?.isActive == true) return

        galleryExportJob = viewModelScope.launch {
            var exportedCount = 0
            var alreadyDownloadedCount = 0
            var failedCount = 0

            requestedIds.forEach { id ->
                val photo = _photos.value.find { it.id == id }
                when {
                    photo == null -> failedCount += 1
                    photo.isDownloaded -> alreadyDownloadedCount += 1
                    else -> {
                        try {
                            deviceGalleryExporter.export(photo)
                            localPhotoStore.markDownloaded(photo.id)
                            exportedCount += 1
                        } catch (_: Exception) {
                            failedCount += 1
                        }
                    }
                }
            }

            if (exportedCount > 0) {
                loadPhotos()
            }
            galleryExportResultChannel.send(
                GalleryExportResult(
                    exportedCount = exportedCount,
                    alreadyDownloadedCount = alreadyDownloadedCount,
                    failedCount = failedCount,
                ),
            )
        }
    }

    fun deletePhotos(photoIds: List<String>) {
        viewModelScope.launch {
            photoIds.forEach { id ->
                localPhotoStore.delete(id)
            }
            loadPhotos()
        }
    }

    fun restorePhotos(photoIds: List<String>) {
        viewModelScope.launch {
            photoIds.forEach { id ->
                localPhotoStore.restore(id)
            }
            loadPhotos()
        }
    }

    fun deletePhotosPermanently(photoIds: List<String>) {
        viewModelScope.launch {
            photoIds.forEach { id ->
                photoFileStorage.deletePhotoFiles(id)
                localPhotoStore.deletePermanently(id)
            }
            loadPhotos()
        }
    }

    fun retryPhotoAnalysis(photoId: String) {
        viewModelScope.launch {
            analysisQueueManager.retry(photoId) { loadPhotos() }
        }
    }

    private fun resumePendingAnalyses() {
        viewModelScope.launch {
            analysisQueueManager.resumePendingJobs { loadPhotos() }
        }
    }

    private fun enrichMetadata(metadata: CaptureMetadata): CaptureMetadata =
        metadata.copy(
            capturedAt = Instant.now(),
            deviceModel = Build.MODEL,
        )

    private fun setReviewAnalysisError(
        photoId: String?,
        message: String,
        photoPersisted: Boolean = _reviewAnalysisState.value.photoPersisted,
    ) {
        _reviewAnalysisState.value = ReviewAnalysisUiState(
            phase = AnalysisPhase.Error(message),
            evaluation = null,
            pendingPhotoId = photoId,
            photoPersisted = photoPersisted,
        )
    }

    private fun reviewErrorMessage(e: Exception, fallback: String): String =
        e.message?.takeIf { it.isNotBlank() } ?: fallback

    private fun clearPendingCapture() {
        savedStateHandle[KEY_CAPTURED_PHOTO_PATH] = null
        savedStateHandle[KEY_CAPTURE_METADATA] = null
        savedStateHandle[KEY_PENDING_PHOTO_ID] = null
        _pendingCaptureMetadata.value = CaptureMetadata()
        _importMode.value = false
    }

    companion object {
        private const val KEY_CAPTURED_PHOTO_PATH = "captured_photo_path"
        private const val KEY_CAPTURE_METADATA = "captured_metadata"
        private const val KEY_PENDING_PHOTO_ID = "pending_photo_id"
        private const val KEY_ACTIVE_DESTINATION = "active_destination"
        private const val KEY_LAST_NON_CAMERA_DESTINATION = "last_non_camera_destination"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val savedStateHandle = createSavedStateHandle()
                val application = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val database = AppDatabase.getInstance(application)
                val localPhotoStore: LocalPhotoStore = RoomLocalPhotoStore(database)
                val analysisJobRepository = RoomAnalysisJobRepository(database.analysisJobDao())
                val photoFileStorage: PhotoFileStorage = PhotoFileStorageImpl(application)
                val deviceGalleryExporter: DeviceGalleryExporter =
                    MediaStoreDeviceGalleryExporter(application)
                val dashboardProgressRepository: DashboardProgressRepository = RoomDashboardProgressRepository(
                    localPhotoStore = localPhotoStore,
                )
                val imagePreprocessor = ImagePreprocessorImpl(application)
                val apiKeyManager = ApiKeyManager(application)
                val geminiClient = GeminiClient(apiKeyManager)
                val photoAnalysisRepository = PhotoAnalysisRepositoryImpl(
                    RemotePostCaptureAnalysisDataSourceImpl(geminiClient, localPhotoStore),
                )
                val analysisCoordinator = PostCaptureAnalysisCoordinator(
                    imagePreprocessor = imagePreprocessor,
                    photoAnalysisRepository = photoAnalysisRepository,
                    localPhotoStore = localPhotoStore,
                )
                val analysisQueueManager = AnalysisQueueManager(
                    localPhotoStore = localPhotoStore,
                    analysisJobRepository = analysisJobRepository,
                    analysisCoordinator = analysisCoordinator,
                )
                AppViewModel(
                    savedStateHandle = savedStateHandle,
                    localPhotoStore = localPhotoStore,
                    photoFileStorage = photoFileStorage,
                    analysisCoordinator = analysisCoordinator,
                    dashboardProgressRepository = dashboardProgressRepository,
                    analysisQueueManager = analysisQueueManager,
                    apiKeyManager = apiKeyManager,
                    deviceGalleryExporter = deviceGalleryExporter,
                )
            }
        }
    }

    fun getApiKey(): String = apiKeyManager.getApiKey()
    fun saveApiKey(key: String) = apiKeyManager.saveApiKey(key)
}
