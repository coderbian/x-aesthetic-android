package com.xaesthetic.app.data.remote

import com.xaesthetic.app.core.analysis.PhotoAnalysisInput
import com.xaesthetic.app.domain.CaptureMetadata
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoAnalysisMapperTest {
    @Test
    fun toDomain_mapsDtoFields() {
        val dto = com.xaesthetic.app.data.remote.dto.PhotoAnalysisResponseDto(
            overallScore = 8.2f,
            lightingScore = 0.85f,
            compositionScore = 0.78f,
            subjectScore = 0.80f,
            backgroundScore = 0.82f,
            shortComment = "Ngắn.",
            detailedComment = "Chi tiết.",
            mainSuggestion = "Gợi ý.",
            provider = "fake",
        )

        val domain = PhotoAnalysisMapper.toDomain(dto)

        assertEquals(82, domain.overallScore)
        assertEquals(0.85f, domain.lightingScore)
        assertEquals("Ngắn.", domain.shortComment)
        assertEquals("Chi tiết.", domain.detailedComment)
        assertEquals("Gợi ý.", domain.mainSuggestion)
        assertEquals("success", domain.analysisStatus)
        assertEquals("fake", domain.provider)
    }
}

class FakeRemotePhotoAnalysisDataSourceTest {
    @Test
    fun analyze_simulateError_throws() {
        val dataSource = FakeRemotePhotoAnalysisDataSource(simulateError = true)
        val input = PhotoAnalysisInput(
            photoId = "p1",
            filePath = "/tmp/photo.jpg",
            metadata = CaptureMetadata(),
        )

        try {
            runBlocking { dataSource.analyze(input) }
            throw AssertionError("Expected AnalysisException")
        } catch (e: AnalysisException) {
            assertTrue(e.message!!.contains("thất bại"))
        }
    }
}
