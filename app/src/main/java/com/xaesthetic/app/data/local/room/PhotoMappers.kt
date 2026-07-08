package com.xaesthetic.app.data.local.room

import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoEvaluation
import java.time.Instant
import java.util.UUID

object PhotoMappers {
    fun toDomain(details: PhotoWithDetails): CapturedPhoto {
        val photo = details.photo
        return CapturedPhoto(
            id = photo.id,
            filePath = photo.filePath,
            thumbnailPath = photo.thumbnailPath,
            createdAt = Instant.ofEpochMilli(photo.createdAt),
            metadata = details.metadata?.toDomain(photo.createdAt) ?: CaptureMetadata(
                capturedAt = Instant.ofEpochMilli(photo.createdAt),
            ),
            evaluation = details.evaluations.firstOrNull()?.toDomain(),
            isFavorite = photo.favorite,
            targetStyle = photo.targetStyle,
            source = photo.source,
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
        )
    }

    fun toEvaluationEntity(
        photoId: String,
        evaluation: PhotoEvaluation,
        existingId: String? = null,
        existingCreatedAt: Long? = null,
    ): PhotoEvaluationEntity {
        val lighting = evaluation.metrics["lighting"] ?: 0f
        val composition = evaluation.metrics["composition"] ?: 0f
        val subject = evaluation.metrics["subject"] ?: 0f
        val background = evaluation.metrics["background"] ?: 0f
        val overall = (evaluation.overallScore?.toFloat() ?: 0f) / 10f

        return PhotoEvaluationEntity(
            id = existingId ?: UUID.randomUUID().toString(),
            photoId = photoId,
            overallScore = overall,
            lightingScore = lighting,
            compositionScore = composition,
            subjectScore = subject,
            backgroundScore = background,
            shortComment = evaluation.summary,
            detailedComment = evaluation.summary,
            mainSuggestion = null,
            analysisStatus = "success",
            createdAt = existingCreatedAt ?: System.currentTimeMillis(),
            provider = evaluation.analyzer.takeIf { it != "pending" },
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
        )
    }

    private fun PhotoEvaluationEntity.toDomain(): PhotoEvaluation {
        return PhotoEvaluation(
            overallScore = (overallScore * 10f).toInt(),
            summary = shortComment,
            feedback = emptyList(),
            metrics = mapOf(
                "lighting" to lightingScore,
                "composition" to compositionScore,
                "subject" to subjectScore,
                "background" to backgroundScore,
            ),
            analyzer = provider ?: "pending",
        )
    }
}
