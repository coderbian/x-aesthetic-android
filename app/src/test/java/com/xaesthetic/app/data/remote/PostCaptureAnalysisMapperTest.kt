package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PostCaptureAnalysisResponseDto
import com.xaesthetic.app.domain.CaptureMetadata
import com.xaesthetic.app.domain.PhotoScoreCalculator
import com.xaesthetic.app.domain.PostCaptureAnalysisRequest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PostCaptureAnalysisMapperTest {
    @Test
    fun toDomain_mapsDtoFieldsAndComputesOverallScore() {
        val dto = PostCaptureAnalysisResponseDto(
            lightingScore = 0.85f,
            compositionScore = 0.78f,
            subjectScore = 0.80f,
            backgroundScore = 0.82f,
            shortComment = "Ngắn.",
            detailedComment = "Chi tiết.",
            mainSuggestion = "Gợi ý.",
            provider = "fake",
        )

        val domain = PostCaptureAnalysisMapper.toDomain(dto)

        assertEquals(
            PhotoScoreCalculator.overallScoreFromFactors(0.85f, 0.78f, 0.80f, 0.82f),
            domain.overallScore,
        )
        assertEquals(0.85f, domain.lightingScore)
        assertEquals("Ngắn.", domain.shortComment)
        assertEquals("Chi tiết.", domain.detailedComment)
        assertEquals("Gợi ý.", domain.mainSuggestion)
        assertEquals("success", domain.analysisStatus)
        assertEquals("fake", domain.provider)
    }
}

class FakeRemotePostCaptureAnalysisDataSourceTest {
    @Test
    fun analyze_simulateError_throws() {
        val dataSource = FakeRemotePostCaptureAnalysisDataSource(simulateError = true)
        val request = PostCaptureAnalysisRequest(
            photoId = "p1",
            image = "/tmp/photo.jpg",
            captureMetadata = CaptureMetadata(),
        )

        try {
            runBlocking {
                dataSource.analyze(
                    PostCaptureAnalysisRequestMapper.toDto(request),
                )
            }
            throw AssertionError("Expected AnalysisException")
        } catch (e: AnalysisException) {
            assertTrue(e.message!!.contains("thất bại"))
        }
    }
}
