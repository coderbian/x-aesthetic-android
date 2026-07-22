package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PreviewHintRequestDto
import com.xaesthetic.app.data.remote.dto.PreviewHintResponseDto

class RemotePreviewHintDataSourceImpl(
    private val geminiClient: GeminiClient
) : RemotePreviewHintDataSource {
    override suspend fun requestHint(request: PreviewHintRequestDto): PreviewHintResponseDto {
        return geminiClient.requestPreviewHint(
            request.lowResImage,
            buildPreviewHintPrompt(request),
        )
    }
}

internal fun buildPreviewHintPrompt(request: PreviewHintRequestDto): String {
    val professionalRequest = request.mode.equals("PROFESSIONAL", ignoreCase = true)
    val settingsInstruction = if (professionalRequest) {
        """
        4. Chính sách đề xuất thông số PROFESSIONAL — AUTO-FIRST, TINH CHỈNH TỐI THIỂU:
           - PROFESSIONAL không có nghĩa là phải chuyển mọi thông số sang manual. Xem Auto và các giá trị hiện tại là baseline ưu tiên.
           - Nếu độ sáng, chi tiết vùng sáng/tối, độ nét và màu đã hài hòa, hãy giữ Auto: bỏ qua professionalSettings. Không điền giá trị chỉ vì schema có field đó.
           - Chỉ trả về field thật sự cần thay đổi; field bị bỏ qua nghĩa là giữ nguyên/Auto. Thông thường chọn tối đa MỘT nhóm: (a) EV, (b) cặp ISO + shutter, hoặc (c) WB. Chỉ dùng hai nhóm khi ảnh cho thấy hai lỗi độc lập, rõ ràng.
           - EV: ưu tiên cho hiệu chỉnh sáng nhẹ khi vẫn nên giữ auto exposure; tăng nhẹ khi chủ thể ngược sáng bị tối, giảm nhẹ khi vùng sáng quan trọng bị cháy. Trả về EV đích tuyệt đối, thường theo bước 0.3; mức thay đổi so với EV hiện tại thường không quá 0.7. Chỉ vượt quá khi ảnh bị cháy sáng hoặc thiếu sáng rõ rệt. Không trả EV cùng cặp ISO + shutter vì EV không còn tác dụng khi manual exposure.
           - ISO + shutter: chỉ chuyển sang manual exposure khi Auto rõ ràng không đáp ứng ý đồ, ví dụ chủ thể chuyển động cần đóng băng, cần motion blur có chủ ý, hoặc cảnh tĩnh low-light có tripod. Luôn trả CẢ HAI field iso và exposureTimeNs như một cặp phơi sáng; exposureTimeNs dùng nanosecond. Giữ exposure gần baseline hiện tại, thường trong 1 stop, dùng ISO thấp nhất hợp lý và không suy đoán chuyển động/rung máy nếu một frame không cho đủ bằng chứng.
           - WB: giữ AUTO khi màu trung tính, nguồn sáng hỗn hợp hoặc không chắc chắn. Chỉ đổi khi có color cast rõ và nguồn sáng ổn định; chọn một preset whiteBalanceMode phù hợp HOẶC một whiteBalanceTemperatureKelvin tinh chỉnh nhẹ, không ép cả hai.
           - Mọi giá trị phải tự nhiên, hài hòa với baseline; tránh tạo hiệu ứng kịch tính nếu người dùng không yêu cầu. Trong message, nói rõ lý do của những field được đề xuất; nếu không cần chỉnh, hãy nói Auto đang phù hợp.
           - Không đề xuất focusMode hoặc focusDistance trong message hay dữ liệu có cấu trúc.
        """.trimIndent()
    } else {
        "4. Không trả về professionalSettings vì camera đang ở AUTO."
    }

    return """
        Hãy đóng vai một huấn luyện viên nhiếp ảnh thận trọng. Phân tích bối cảnh và các yếu tố trong ảnh preview để đưa ra hướng dẫn chụp ảnh tốt hơn mà không over-correct.
        Thông số camera hiện tại (các giá trị ISO/shutter có thể là readout do Auto đo, hãy xem chúng là baseline chứ không mặc định là manual):
        - Chế độ: ${request.mode ?: "Auto"}
        - Tỉ lệ khung hình: ${request.ratio ?: "Mặc định"}
        - Lưới bố cục đang bật: ${request.gridMode ?: "Không bật"}
        - Tiêu cự zoom: ${request.lensZoom ?: "1x"}
        - Flash: ${request.flashMode ?: "Auto/không xác định"}
        - ISO/readout hiện tại: ${request.iso ?: "Auto/không xác định"}
        - Shutter/readout hiện tại: ${request.shutterSpeedNs?.let { "${it / 1_000_000.0}ms" } ?: "Auto/không xác định"}
        - White balance hiện tại: ${request.whiteBalance ?: "Auto/không xác định"}
        - EV hiện tại: ${request.ev ?: "0.0"}

        Yêu cầu:
        1. Phân tích bối cảnh (ví dụ: phong cảnh, chân dung, đồ ăn, macro) và phân biệt lỗi thật sự với lựa chọn thẩm mỹ có thể chấp nhận.
        2. Đánh giá bố cục hiện tại và chọn đúng một lưới phù hợp nhất trong:
           RULE_OF_THIRDS, DIAGONAL, TRIANGLE, L_SHAPE, RADIAL, CIRCLE, CENTERED.
        3. Hướng dẫn ngắn gọn (2-3 câu Tiếng Việt), ưu tiên thay đổi bố cục/góc máy trước khi các thông số Auto đã hợp lý.
        $settingsInstruction
        5. ${request.instruction}
    """.trimIndent()
}
