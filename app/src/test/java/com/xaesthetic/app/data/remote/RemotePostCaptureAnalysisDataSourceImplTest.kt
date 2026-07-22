package com.xaesthetic.app.data.remote

import com.xaesthetic.app.domain.CaptureMetadata
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemotePostCaptureAnalysisDataSourceImplTest {
    @Test
    fun filmPrompt_evaluatesIntentWithoutPenalizingPresetTraits() {
        val prompt = buildPostCaptureAnalysisPrompt(
            metadata = CaptureMetadata(captureMode = "AUTO"),
            targetStyle = "Film",
            categoryPrompt = "Phân loại bối cảnh.",
        )

        assertTrue(prompt.contains("Phong cách chụp: Film"))
        assertTrue(prompt.contains("Ảnh đã được app áp dụng preset"))
        assertTrue(prompt.contains("Không trừ điểm cho đặc tính có chủ ý"))
        assertTrue(prompt.contains("mức độ phù hợp với phong cách đã chọn"))
    }

    @Test
    fun unspecifiedStyle_usesNeutralEvaluation() {
        val prompt = buildPostCaptureAnalysisPrompt(
            metadata = CaptureMetadata(),
            targetStyle = null,
            categoryPrompt = "Phân loại bối cảnh.",
        )

        assertTrue(prompt.contains("Không chỉ định; đánh giá ảnh trung tính"))
        assertFalse(prompt.contains("mức độ phù hợp với phong cách đã chọn"))
    }
}
