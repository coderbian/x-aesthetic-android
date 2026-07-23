package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PreviewHintRequestDto
import com.xaesthetic.app.data.remote.dto.PreviewProfessionalSettingsDto
import com.xaesthetic.app.domain.PreviewCompositionGuide
import com.xaesthetic.app.domain.PreviewHintCategory
import com.xaesthetic.app.domain.WhiteBalanceMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreviewHintMapperTest {
    @Test
    fun toDomain_mapsDtoFields() {
        val dto = com.xaesthetic.app.data.remote.dto.PreviewHintResponseDto(
            message = "Câu một. Câu hai. Câu ba.",
            category = "composition",
            confidence = 0.85f,
            recommendedCompositionGuide = "RULE_OF_THIRDS",
            professionalSettings = PreviewProfessionalSettingsDto(
                iso = 400,
                exposureTimeNs = 8_000_000L,
                whiteBalanceMode = "DAYLIGHT",
                exposureCompensation = 0.3f,
            ),
        )

        val domain = PreviewHintMapper.toDomain(dto)

        assertEquals("Câu một. Câu hai. Câu ba.", domain.message)
        assertEquals(PreviewHintCategory.COMPOSITION, domain.category)
        assertEquals(0.85f, domain.confidence)
        assertEquals(PreviewCompositionGuide.RULE_OF_THIRDS, domain.recommendedCompositionGuide)
        assertEquals(400, domain.professionalSettings?.iso)
        assertEquals(8_000_000L, domain.professionalSettings?.exposureTimeNs)
        assertEquals(WhiteBalanceMode.Daylight, domain.professionalSettings?.whiteBalanceMode)
        assertEquals(0.3f, domain.professionalSettings?.exposureCompensation)
    }
}

class PreviewHintRequestMapperTest {
    @Test
    fun toDto_includesInstruction() {
        val dto = PreviewHintRequestMapper.toDto(
            com.xaesthetic.app.domain.PreviewHintRequest(
                lowResImage = "/cache/preview.jpg",
                mode = "AUTO",
            ),
        )

        assertEquals("/cache/preview.jpg", dto.lowResImage)
        assertTrue(dto.instruction.contains("at most 2"))
        assertTrue(dto.instruction.contains("Do not include scores"))
    }
}

class FakeRemotePreviewHintDataSourceTest {
    @Test
    fun requestHint_simulateError_throws() {
        val dataSource = FakeRemotePreviewHintDataSource(simulateError = true)
        val request = PreviewHintRequestDto(lowResImage = "/cache/preview.jpg")

        try {
            runBlocking { dataSource.requestHint(request) }
            throw AssertionError("Expected PreviewHintException")
        } catch (e: PreviewHintException) {
            assertTrue(e.message!!.contains("gợi ý"))
        }
    }

    @Test
    fun requestHint_proLowIsoFastShutter_suggestsExposure() = runBlocking {
        val dataSource = FakeRemotePreviewHintDataSource()
        val request = PreviewHintRequestDto(
            lowResImage = "/cache/preview.jpg",
            mode = "PROFESSIONAL",
            iso = 200,
            shutterSpeedNs = 2_000_000L,
        )

        val dto = dataSource.requestHint(request)

        assertEquals("exposure", dto.category)
        assertTrue(dto.message.contains("ISO"))
        assertEquals("RULE_OF_THIRDS", dto.recommendedCompositionGuide)
        assertEquals(400, dto.professionalSettings?.iso)
        assertEquals(8_000_000L, dto.professionalSettings?.exposureTimeNs)
    }

    @Test
    fun requestHint_ruleOfThirdsGrid_suggestsComposition() = runBlocking {
        val dataSource = FakeRemotePreviewHintDataSource()
        val request = PreviewHintRequestDto(
            lowResImage = "/cache/preview.jpg",
            gridMode = "RuleOfThirds",
        )

        val dto = dataSource.requestHint(request)

        assertEquals("composition", dto.category)
        assertTrue(dto.message.contains("hậu cảnh"))
    }
}
