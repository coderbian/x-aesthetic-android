package com.xaesthetic.app.data.local

import com.google.gson.Gson
import com.xaesthetic.app.domain.CaptureMetadata
import java.time.Instant

object CaptureMetadataCodec {
    private val gson = Gson()

    fun encode(metadata: CaptureMetadata): String = gson.toJson(metadata.toDto())

    fun decode(encoded: String?): CaptureMetadata {
        if (encoded.isNullOrBlank()) return CaptureMetadata()
        return runCatching {
            gson.fromJson(encoded, CaptureMetadataDto::class.java).toDomain()
        }.getOrDefault(CaptureMetadata())
    }

    private data class CaptureMetadataDto(
        val capturedAtMillis: Long = System.currentTimeMillis(),
        val captureMode: String? = null,
        val aspectRatio: String? = null,
        val compositionGuide: String? = null,
        val timerSeconds: Int? = null,
        val iso: Int? = null,
        val exposureTimeNs: Long? = null,
        val whiteBalanceMode: String? = null,
        val whiteBalanceTemperatureKelvin: Int? = null,
        val exposureCompensation: Float? = null,
        val focusMode: String? = null,
        val focusDistance: Float? = null,
        val horizonAngleDegrees: Float? = null,
        val contextLabel: String? = null,
        val lensZoom: String? = null,
        val flashMode: String? = null,
        val targetStyle: String? = null,
        val deviceModel: String? = null,
    )

    private fun CaptureMetadata.toDto() = CaptureMetadataDto(
        capturedAtMillis = capturedAt.toEpochMilli(),
        captureMode = captureMode,
        aspectRatio = aspectRatio,
        compositionGuide = compositionGuide,
        timerSeconds = timerSeconds,
        iso = iso,
        exposureTimeNs = exposureTimeNs,
        whiteBalanceMode = whiteBalanceMode,
        whiteBalanceTemperatureKelvin = whiteBalanceTemperatureKelvin,
        exposureCompensation = exposureCompensation,
        focusMode = focusMode,
        focusDistance = focusDistance,
        horizonAngleDegrees = horizonAngleDegrees,
        contextLabel = contextLabel,
        lensZoom = lensZoom,
        flashMode = flashMode,
        targetStyle = targetStyle,
        deviceModel = deviceModel,
    )

    private fun CaptureMetadataDto.toDomain() = CaptureMetadata(
        capturedAt = Instant.ofEpochMilli(capturedAtMillis),
        captureMode = captureMode,
        aspectRatio = aspectRatio,
        compositionGuide = compositionGuide,
        timerSeconds = timerSeconds,
        iso = iso,
        exposureTimeNs = exposureTimeNs,
        whiteBalanceMode = whiteBalanceMode,
        whiteBalanceTemperatureKelvin = whiteBalanceTemperatureKelvin,
        exposureCompensation = exposureCompensation,
        focusMode = focusMode,
        focusDistance = focusDistance,
        horizonAngleDegrees = horizonAngleDegrees,
        contextLabel = contextLabel,
        lensZoom = lensZoom,
        flashMode = flashMode,
        targetStyle = targetStyle,
        deviceModel = deviceModel,
    )
}
