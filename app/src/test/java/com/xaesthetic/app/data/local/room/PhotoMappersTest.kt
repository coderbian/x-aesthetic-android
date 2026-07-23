package com.xaesthetic.app.data.local.room

import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoEvaluation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class PhotoMappersTest {
    private val createdAt = Instant.parse("2026-01-15T10:00:00Z")
    private val createdAtMillis = createdAt.toEpochMilli()

    @Test
    fun toDomain_mapsPhotoMetadataAndEvaluation() {
        val details = PhotoWithDetails(
            photo = PhotoEntity(
                id = "photo-1",
                filePath = "/files/photos/photo-1.jpg",
                thumbnailPath = "/files/photos/thumbnails/photo-1.jpg",
                createdAt = createdAtMillis,
                favorite = true,
                targetStyle = "portrait",
                source = "camera",
                isDeleted = true,
                isDownloaded = true,
            ),
            metadata = CaptureMetadataEntity(
                photoId = "photo-1",
                mode = "PROFESSIONAL",
                ratio = "3:4",
                gridMode = "RuleOfThirds",
                timer = "3",
                iso = 400,
                shutterSpeedNs = 33_333_333L,
                whiteBalance = 5500,
                ev = 0.5f,
                focusMode = "AUTO",
                focusDistance = 1.2f,
            ),
            evaluations = listOf(
                PhotoEvaluationEntity(
                    id = "eval-1",
                    photoId = "photo-1",
                    overallScore = 8.4f,
                    lightingScore = 0.85f,
                    compositionScore = 0.78f,
                    subjectScore = 0.80f,
                    backgroundScore = 0.82f,
                    shortComment = "Ánh sáng tốt.",
                    detailedComment = "Ánh sáng tốt và bố cục cân đối.",
                    mainSuggestion = "Thử góc thấp hơn.",
                    analysisStatus = "success",
                    createdAt = createdAtMillis,
                    provider = "fake",
                ),
            ),
        )

        val domain = PhotoMappers.toDomain(details)

        assertEquals("photo-1", domain.id)
        assertEquals("/files/photos/photo-1.jpg", domain.filePath)
        assertEquals("/files/photos/thumbnails/photo-1.jpg", domain.thumbnailPath)
        assertEquals(true, domain.isFavorite)
        assertEquals("portrait", domain.targetStyle)
        assertEquals("portrait", domain.metadata.targetStyle)
        assertEquals(true, domain.isDeleted)
        assertEquals(true, domain.isDownloaded)
        assertEquals("PROFESSIONAL", domain.metadata.captureMode)
        assertEquals("3:4", domain.metadata.aspectRatio)
        assertEquals("RuleOfThirds", domain.metadata.compositionGuide)
        assertEquals(3, domain.metadata.timerSeconds)
        assertEquals(400, domain.metadata.iso)
        assertEquals(33_333_333L, domain.metadata.exposureTimeNs)
        assertEquals(5500, domain.metadata.whiteBalanceTemperatureKelvin)
        assertEquals(0.5f, domain.metadata.exposureCompensation)
        assertNotNull(domain.evaluation)
        assertEquals(84, domain.evaluation?.overallScore)
        assertEquals("Ánh sáng tốt.", domain.evaluation?.summary)
        assertEquals(0.85f, domain.evaluation?.metrics?.get("lighting"))
        assertEquals("fake", domain.evaluation?.analyzer)
    }

    @Test
    fun toEvaluationEntity_convertsOverallScoreFromIntToFloat() {
        val evaluation = PhotoEvaluation(
            overallScore = 75,
            lightingScore = 0.7f,
            compositionScore = 0.6f,
            subjectScore = 0.65f,
            backgroundScore = 0.55f,
            shortComment = "Tóm tắt ngắn",
            detailedComment = "Chi tiết dài hơn.",
            analysisStatus = "success",
            provider = "backend",
        )

        val entity = PhotoMappers.toEvaluationEntity("photo-1", evaluation)

        assertEquals(7.5f, entity.overallScore)
        assertEquals("Tóm tắt ngắn", entity.shortComment)
        assertEquals("backend", entity.provider)
        assertEquals(0.7f, entity.lightingScore)
    }

    @Test
    fun roundTrip_domainToEntitiesAndBack_preservesCoreFields() {
        val original = CapturedPhoto(
            id = "photo-2",
            filePath = "/cache/capture.jpg",
            createdAt = createdAt,
            metadata = CaptureMetadata(
                captureMode = "AUTO",
                aspectRatio = "1:1",
                compositionGuide = "Center",
                timerSeconds = 5,
            ),
            evaluation = PhotoEvaluation(
                overallScore = 90,
                lightingScore = 0.9f,
                compositionScore = 0.88f,
                subjectScore = 0.86f,
                backgroundScore = 0.84f,
                shortComment = "Rất tốt",
                detailedComment = "Rất tốt chi tiết.",
                analysisStatus = "success",
                provider = "fake",
            ),
            isFavorite = false,
            source = "camera",
            isDeleted = true,
            isDownloaded = true,
        )

        val details = PhotoWithDetails(
            photo = PhotoMappers.toPhotoEntity(original),
            metadata = PhotoMappers.toMetadataEntity(original.id, original.metadata),
            evaluations = listOf(
                PhotoMappers.toEvaluationEntity(original.id, original.evaluation!!),
            ),
        )

        val restored = PhotoMappers.toDomain(details)

        assertEquals(original.id, restored.id)
        assertEquals(original.filePath, restored.filePath)
        assertEquals(original.metadata.captureMode, restored.metadata.captureMode)
        assertEquals(original.metadata.aspectRatio, restored.metadata.aspectRatio)
        assertEquals(original.evaluation?.overallScore, restored.evaluation?.overallScore)
        assertEquals(original.evaluation?.summary, restored.evaluation?.summary)
        assertEquals(original.isDeleted, restored.isDeleted)
        assertEquals(original.isDownloaded, restored.isDownloaded)
    }

    @Test
    fun toMetadataEntity_mapsLensFlashAndDevice() {
        val metadata = CaptureMetadata(
            captureMode = "AUTO",
            aspectRatio = "1:1",
            lensZoom = "2",
            flashMode = "Auto",
            deviceModel = "Pixel 8",
        )

        val entity = PhotoMappers.toMetadataEntity("photo-1", metadata)

        assertEquals("2", entity.lensZoom)
        assertEquals("Auto", entity.flashMode)
        assertEquals("Pixel 8", entity.deviceModel)
    }

    @Test
    fun toDomain_withoutMetadataOrEvaluation_usesDefaults() {
        val details = PhotoWithDetails(
            photo = PhotoEntity(
                id = "photo-3",
                filePath = "/files/photo-3.jpg",
                createdAt = createdAtMillis,
            ),
            metadata = null,
            evaluations = emptyList(),
        )

        val domain = PhotoMappers.toDomain(details)

        assertEquals(createdAt, domain.metadata.capturedAt)
        assertNull(domain.evaluation)
    }
}
