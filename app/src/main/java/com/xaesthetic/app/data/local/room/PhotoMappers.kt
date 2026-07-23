package com.xaesthetic.app.data.local.room

import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoEvaluation
import java.time.Instant
import java.util.UUID

object PhotoMappers {
    fun toDomain(details: PhotoWithDetails): CapturedPhoto {
        val photo = details.photo
        val metadata = (details.metadata?.toDomain(photo.createdAt) ?: CaptureMetadata(
                capturedAt = Instant.ofEpochMilli(photo.createdAt),
            )
        ).copy(targetStyle = photo.targetStyle)
        val evaluation = details.evaluations.firstOrNull()?.toDomain()?.copy(
            contextLabel = metadata.contextLabel
        )
        return CapturedPhoto(
            id = photo.id,
            filePath = photo.filePath,
            thumbnailPath = photo.thumbnailPath,
            createdAt = Instant.ofEpochMilli(photo.createdAt),
            metadata = metadata,
            evaluation = evaluation,
            isFavorite = photo.favorite,
            targetStyle = photo.targetStyle,
            source = photo.source,
            isDeleted = photo.isDeleted,
            isDownloaded = photo.isDownloaded,
        )
    }

    fun toPhotoEntity(photo: CapturedPhoto): PhotoEntity {
        return PhotoEntity(
            id = photo.id,
            filePath = photo.filePath,
            thumbnailPath = photo.thumbnailPath,
            createdAt = photo.createdAt.toEpochMilli(),
            favorite = photo.isFavorite,
            targetStyle = photo.targetStyle,
            source = photo.source,
            isDeleted = photo.isDeleted,
            isDownloaded = photo.isDownloaded,
        )
    }

    fun toMetadataEntity(photoId: String, metadata: CaptureMetadata): CaptureMetadataEntity {
        return CaptureMetadataEntity(
            photoId = photoId,
            mode = metadata.captureMode ?: "AUTO",
            ratio = metadata.aspectRatio ?: "3:4",
            gridMode = metadata.compositionGuide,
            timer = metadata.timerSeconds?.toString(),
            lensZoom = metadata.lensZoom,
            flashMode = metadata.flashMode,
            iso = metadata.iso,
            shutterSpeedNs = metadata.exposureTimeNs,
            whiteBalance = metadata.whiteBalanceTemperatureKelvin,
            ev = metadata.exposureCompensation,
            focusMode = metadata.focusMode,
            focusDistance = metadata.focusDistance,
            deviceModel = metadata.deviceModel,
            contextLabel = metadata.contextLabel,
        )
    }

    fun toEvaluationEntity(
        photoId: String,
        evaluation: PhotoEvaluation,
        existingId: String? = null,
        existingCreatedAt: Long? = null,
    ): PhotoEvaluationEntity {
        return PhotoEvaluationEntity(
            id = existingId ?: UUID.randomUUID().toString(),
            photoId = photoId,
            overallScore = (evaluation.overallScore?.toFloat() ?: 0f) / 10f,
            lightingScore = evaluation.lightingScore,
            compositionScore = evaluation.compositionScore,
            subjectScore = evaluation.subjectScore,
            backgroundScore = evaluation.backgroundScore,
            shortComment = evaluation.shortComment,
            detailedComment = evaluation.detailedComment.ifBlank { evaluation.shortComment },
            mainSuggestion = evaluation.mainSuggestion,
            analysisStatus = evaluation.analysisStatus,
            createdAt = evaluation.createdAt?.toEpochMilli() ?: existingCreatedAt ?: System.currentTimeMillis(),
            provider = evaluation.provider,
        )
    }

    private fun CaptureMetadataEntity.toDomain(photoCreatedAtMillis: Long): CaptureMetadata {
        return CaptureMetadata(
            capturedAt = Instant.ofEpochMilli(photoCreatedAtMillis),
            captureMode = mode,
            aspectRatio = ratio,
            compositionGuide = gridMode,
            timerSeconds = timer?.toIntOrNull(),
            iso = iso,
            exposureTimeNs = shutterSpeedNs,
            whiteBalanceTemperatureKelvin = whiteBalance,
            exposureCompensation = ev,
            focusMode = focusMode,
            focusDistance = focusDistance,
            lensZoom = lensZoom,
            flashMode = flashMode,
            deviceModel = deviceModel,
            contextLabel = contextLabel,
        )
    }

    private fun PhotoEvaluationEntity.toDomain(): PhotoEvaluation {
        return PhotoEvaluation(
            overallScore = (overallScore * 10f).toInt(),
            lightingScore = lightingScore,
            compositionScore = compositionScore,
            subjectScore = subjectScore,
            backgroundScore = backgroundScore,
            shortComment = shortComment,
            detailedComment = detailedComment,
            mainSuggestion = mainSuggestion,
            analysisStatus = analysisStatus,
            createdAt = Instant.ofEpochMilli(createdAt),
            provider = provider,
        )
    }
}
