package com.xaesthetic.app.data.local

import com.xaesthetic.app.domain.CaptureMetadata
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class CaptureMetadataCodecTest {
  private val sample = CaptureMetadata(
        capturedAt = Instant.parse("2026-01-15T10:00:00Z"),
        captureMode = "PROFESSIONAL",
        aspectRatio = "3:4",
        compositionGuide = "RuleOfThirds",
        timerSeconds = 3,
        iso = 400,
        exposureTimeNs = 33_333_333L,
        whiteBalanceMode = "AUTO",
        whiteBalanceTemperatureKelvin = 5500,
        exposureCompensation = 0.5f,
        focusMode = "AUTO",
        focusDistance = 1.2f,
        horizonAngleDegrees = 2.5f,
        lensZoom = "2",
        flashMode = "Auto",
        targetStyle = "Film",
        deviceModel = "Pixel 8",
    )

    @Test
    fun encodeDecode_roundTrip_preservesFields() {
        val encoded = CaptureMetadataCodec.encode(sample)
        val decoded = CaptureMetadataCodec.decode(encoded)

        assertEquals(sample.captureMode, decoded.captureMode)
        assertEquals(sample.aspectRatio, decoded.aspectRatio)
        assertEquals(sample.compositionGuide, decoded.compositionGuide)
        assertEquals(sample.timerSeconds, decoded.timerSeconds)
        assertEquals(sample.iso, decoded.iso)
        assertEquals(sample.exposureTimeNs, decoded.exposureTimeNs)
        assertEquals(sample.whiteBalanceMode, decoded.whiteBalanceMode)
        assertEquals(sample.whiteBalanceTemperatureKelvin, decoded.whiteBalanceTemperatureKelvin)
        assertEquals(sample.exposureCompensation, decoded.exposureCompensation)
        assertEquals(sample.focusMode, decoded.focusMode)
        assertEquals(sample.focusDistance, decoded.focusDistance)
        assertEquals(sample.horizonAngleDegrees, decoded.horizonAngleDegrees)
        assertEquals(sample.lensZoom, decoded.lensZoom)
        assertEquals(sample.flashMode, decoded.flashMode)
        assertEquals(sample.targetStyle, decoded.targetStyle)
        assertEquals(sample.deviceModel, decoded.deviceModel)
    }

    @Test
    fun decode_nullOrBlank_returnsDefault() {
        val decoded = CaptureMetadataCodec.decode(null)
        assertNull(decoded.captureMode)
        assertNull(decoded.lensZoom)
    }
}
