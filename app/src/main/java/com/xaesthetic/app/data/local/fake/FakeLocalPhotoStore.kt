package com.xaesthetic.app.data.local.fake

import com.xaesthetic.app.core.analysis.RuleFeedback
import com.xaesthetic.app.data.local.LocalPhotoStore
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoEvaluation
import java.time.Instant

/**
 * In-memory photo store for unit tests and Compose previews only.
 * Do not wire into production [com.xaesthetic.app.presentation.navigation.AppViewModel.Factory].
 */
class FakeLocalPhotoStore(
    initialPhotos: List<CapturedPhoto> = emptyList(),
) : LocalPhotoStore {
    private val photos = initialPhotos.toMutableList()

    override suspend fun save(photo: CapturedPhoto): CapturedPhoto {
        val index = photos.indexOfFirst { it.id == photo.id }
        if (index >= 0) {
            photos[index] = photo
        } else {
            photos.add(0, photo)
        }
        return photo
    }

    override suspend fun getAll(): List<CapturedPhoto> = photos.filter { !it.isDeleted }

    override suspend fun getDeleted(): List<CapturedPhoto> = photos.filter { it.isDeleted }

    override suspend fun markDownloaded(id: String) {
        val index = photos.indexOfFirst { it.id == id }
        if (index >= 0) {
            photos[index] = photos[index].copy(isDownloaded = true)
        }
    }

    override suspend fun delete(id: String) {
        val index = photos.indexOfFirst { it.id == id }
        if (index >= 0) {
            photos[index] = photos[index].copy(isDeleted = true)
        }
    }

    override suspend fun restore(id: String) {
        val index = photos.indexOfFirst { it.id == id }
        if (index >= 0) {
            photos[index] = photos[index].copy(isDeleted = false)
        }
    }

    override suspend fun deletePermanently(id: String) {
        photos.removeAll { it.id == id }
    }

    companion object {
        fun samplePhoto(
            id: String = "sample-1",
            filePath: String = "https://example.com/photo.jpg",
            score: Int = 84,
        ): CapturedPhoto {
            return CapturedPhoto(
                id = id,
                filePath = filePath,
                createdAt = Instant.now(),
                isFavorite = false,
                metadata = CaptureMetadata(
                    captureMode = "AUTO",
                    aspectRatio = "3:4",
                ),
                evaluation = PhotoEvaluation(
                    overallScore = score,
                    lightingScore = 0.75f,
                    compositionScore = 0.78f,
                    subjectScore = 0.80f,
                    backgroundScore = 0.82f,
                    shortComment = "Ảnh mẫu cho preview hoặc test.",
                    detailedComment = "Ảnh mẫu chi tiết cho preview hoặc test.",
                    analysisStatus = "success",
                    provider = "fake",
                    feedback = listOf(
                        RuleFeedback(
                            source = "CompositionRule",
                            title = "Bố cục",
                            message = "Chủ thể được sắp xếp hợp lý.",
                            scoreImpact = 0.4f,
                            tags = listOf("Composition"),
                        ),
                    ),
                ),
            )
        }
    }
}
