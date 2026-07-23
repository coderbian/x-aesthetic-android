package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PreviewHintRequestDto
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemotePreviewHintDataSourceImplTest {
    @Test
    fun professionalPrompt_allowsStyleDrivenManualRefinement() {
        val prompt = buildPreviewHintPrompt(
            PreviewHintRequestDto(
                lowResImage = "preview.jpg",
                mode = "PROFESSIONAL",
                flashMode = "Off",
                iso = 200,
                shutterSpeedNs = 16_666_667L,
                whiteBalance = "Auto",
                ev = 0f,
                targetStyle = "Film",
            ),
        )

        assertTrue(prompt.contains("STYLE-AWARE, AUTO-PREFERRED"))
        assertTrue(prompt.contains("Không bỏ qua professionalSettings chỉ vì Auto"))
        assertTrue(prompt.contains("cùng lúc nếu chúng bổ trợ cho cùng phong cách"))
        assertTrue(prompt.contains("Luôn trả CẢ HAI field iso và exposureTimeNs"))
        assertTrue(prompt.contains("Không trả EV cùng cặp ISO + shutter"))
        assertTrue(prompt.contains("nguồn sáng ổn định"))
        assertTrue(prompt.contains("ISO/shutter có thể là readout do Auto đo"))
        assertTrue(prompt.contains("White balance hiện tại: Auto"))
        assertTrue(prompt.contains("Flash: Off"))
        assertTrue(prompt.contains("Phong cách chụp đã chọn: Film"))
        assertTrue(prompt.contains("underexposure nhẹ để giữ highlight"))
        assertTrue(prompt.contains("Không dùng thông số camera chỉ để sao chép filter"))
        assertTrue(prompt.contains("Không nhắc tên hay lặp lại lưới trong recommendedCompositionGuide"))
    }

    @Test
    fun blackAndWhitePrompt_prioritizesToneAndKeepsWhiteBalanceAuto() {
        val prompt = buildPreviewHintPrompt(
            PreviewHintRequestDto(
                lowResImage = "preview.jpg",
                mode = "AUTO",
                targetStyle = "Black & White",
            ),
        )

        assertTrue(prompt.contains("tương phản sáng tối"))
        assertTrue(prompt.contains("không đề xuất dựa trên độ rực màu"))
        assertTrue(prompt.contains("thường giữ WB Auto"))
    }

    @Test
    fun autoPrompt_forbidsProfessionalSettings() {
        val prompt = buildPreviewHintPrompt(
            PreviewHintRequestDto(
                lowResImage = "preview.jpg",
                mode = "AUTO",
            ),
        )

        assertTrue(prompt.contains("Không trả về professionalSettings"))
        assertFalse(prompt.contains("STYLE-AWARE, AUTO-PREFERRED"))
    }

    @Test
    fun unspecifiedStylePrompt_staysNeutralAndForbidsStyleRecommendation() {
        val prompt = buildPreviewHintPrompt(
            PreviewHintRequestDto(
                lowResImage = "preview.jpg",
                mode = "PROFESSIONAL",
            ),
        )

        assertTrue(prompt.contains("Phong cách chụp: None"))
        assertTrue(prompt.contains("Không đề xuất, không so sánh và không nhắc đến"))
        assertTrue(prompt.contains("NEUTRAL, TECHNICAL-ONLY"))
        assertTrue(prompt.contains("Không nhắc tên hay lặp lại lưới trong recommendedCompositionGuide"))
        assertFalse(prompt.contains("recommendedCaptureStyle"))
        assertFalse(prompt.contains("Natural"))
        assertFalse(prompt.contains("Film"))
    }
}
