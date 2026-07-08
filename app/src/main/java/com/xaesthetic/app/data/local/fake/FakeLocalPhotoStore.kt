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

    override suspend fun getAll(): List<CapturedPhoto> = photos.toList()

    override suspend fun delete(id: String) {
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
                    summary = "Ảnh mẫu cho preview hoặc test.",
                    feedback = listOf(
                        RuleFeedback(
                            source = "CompositionRule",
                            title = "Bố cục",
                            message = "Chủ thể được sắp xếp hợp lý.",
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
                    analyzer = "fake",
                ),
            )
        }
    }
}
