package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PreviewHintRequestDto
import com.xaesthetic.app.data.remote.dto.PreviewHintResponseDto

class RemotePreviewHintDataSourceImpl(
    private val geminiClient: GeminiClient
) : RemotePreviewHintDataSource {
    override suspend fun requestHint(request: PreviewHintRequestDto): PreviewHintResponseDto {
        val professionalRequest = request.mode.equals("PROFESSIONAL", ignoreCase = true)
        val settingsInstruction = if (professionalRequest) {
            """
            4. Đề xuất bộ thông số PROFESSIONAL có cấu trúc: ISO, exposureTimeNs, whiteBalanceMode,
               whiteBalanceTemperatureKelvin và exposureCompensation.
               ISO và tốc độ màn trập phải là giá trị số thực tế, hợp lý cho cảnh; exposureTimeNs dùng nanosecond.
               Không đề xuất focusMode hoặc focusDistance trong nội dung hoặc dữ liệu có cấu trúc.
            """.trimIndent()
        } else {
            "4. Không trả về professionalSettings vì camera đang ở AUTO."
        }
        val prompt = """
            Hãy đóng vai là một huấn luyện viên nhiếp ảnh AI. Phân tích bối cảnh và các yếu tố trong ảnh preview để đưa ra hướng dẫn chụp ảnh tốt hơn.
            Thông số camera hiện tại:
            - Chế độ: ${request.mode ?: "Auto"}
            - Tỉ lệ khung hình: ${request.ratio ?: "Mặc định"}
            - Lưới bố cục đang bật: ${request.gridMode ?: "Không bật"}
            - Tiêu cự zoom: ${request.lensZoom ?: "1x"}
            - ISO: ${request.iso ?: "Auto"}
            - Tốc độ màn trập: ${request.shutterSpeedNs?.let { "${it / 1_000_000}ms" } ?: "Auto"}
            - EV (Bù sáng): ${request.ev ?: "0.0"}
            
            Yêu cầu:
            1. Phân tích bối cảnh (Ví dụ: phong cảnh, chân dung, đồ ăn, macro, v.v.).
            2. Đánh giá bố cục hiện tại và chọn đúng một lưới phù hợp nhất trong:
               RULE_OF_THIRDS, DIAGONAL, TRIANGLE, L_SHAPE, RADIAL, CIRCLE, CENTERED.
            3. Hướng dẫn ngắn gọn (2-3 câu Tiếng Việt) cách căn chỉnh góc máy (ví dụ: hạ thấp máy, di chuyển sang trái, giữ thăng bằng đường chân trời) hoặc thông số để chụp đẹp hơn.
            $settingsInstruction
            5. ${request.instruction}
        """.trimIndent()
        
        return geminiClient.requestPreviewHint(request.lowResImage, prompt)
    }
}
