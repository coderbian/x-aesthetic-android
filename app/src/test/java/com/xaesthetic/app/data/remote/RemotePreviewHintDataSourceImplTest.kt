package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PreviewHintRequestDto
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemotePreviewHintDataSourceImplTest {
    @Test
    fun professionalPrompt_prefersAutoAndConstrainsManualChanges() {
        val prompt = buildPreviewHintPrompt(
            PreviewHintRequestDto(
                lowResImage = "preview.jpg",
                mode = "PROFESSIONAL",
                flashMode = "Off",
                iso = 200,
                shutterSpeedNs = 16_666_667L,
                whiteBalance = "Auto",
                ev = 0f,
            ),
        )

        assertTrue(prompt.contains("AUTO-FIRST, TINH CHỈNH TỐI THIỂU"))
        assertTrue(prompt.contains("bỏ qua professionalSettings"))
        assertTrue(prompt.contains("tối đa MỘT nhóm"))
        assertTrue(prompt.contains("Luôn trả CẢ HAI field iso và exposureTimeNs"))
        assertTrue(prompt.contains("Không trả EV cùng cặp ISO + shutter"))
        assertTrue(prompt.contains("giữ AUTO khi màu trung tính"))
        assertTrue(prompt.contains("ISO/shutter có thể là readout do Auto đo"))
        assertTrue(prompt.contains("White balance hiện tại: Auto"))
        assertTrue(prompt.contains("Flash: Off"))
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
        assertFalse(prompt.contains("AUTO-FIRST, TINH CHỈNH TỐI THIỂU"))
    }
}
