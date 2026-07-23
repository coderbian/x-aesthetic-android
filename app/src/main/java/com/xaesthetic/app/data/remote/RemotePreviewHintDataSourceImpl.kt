package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PreviewHintRequestDto
import com.xaesthetic.app.data.remote.dto.PreviewHintResponseDto
import com.xaesthetic.app.domain.CaptureStyle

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
    val captureStyle = request.targetStyle
        ?.takeIf { it.isNotBlank() }
        ?.let(CaptureStyle::fromValue)
        ?.takeUnless(CaptureStyle::isNone)
    val settingsInstruction = when {
        !professionalRequest -> "4. Không trả về professionalSettings vì camera đang ở AUTO."
        captureStyle == null -> {
            """
            4. Chính sách đề xuất thông số PROFESSIONAL — NEUTRAL, TECHNICAL-ONLY:
               - User chưa chọn phong cách. Giữ toàn bộ advice và professionalSettings trung tính, chỉ dựa trên bằng chứng kỹ thuật trong frame hiện tại; không đề xuất, không nhắc đến, không so sánh phong cách, preset, filter hoặc color grade.
               - Auto và các giá trị hiện tại là baseline hữu ích. Chỉ trả professionalSettings khi một thay đổi nhỏ khắc phục hoặc giảm rủi ro kỹ thuật rõ ràng về phơi sáng, motion, highlight, low-light, hoặc white balance/da dưới nguồn sáng ổn định.
               - Chỉ trả về field có lý do cụ thể; field bị bỏ qua nghĩa là giữ nguyên/Auto. Có thể trả một nhóm phơi sáng (EV hoặc cặp ISO + shutter) và WB cùng lúc nếu chúng cùng giải quyết một vấn đề kỹ thuật. Đừng tạo nhiều thay đổi không liên quan.
               - EV: ưu tiên cho hiệu chỉnh sáng nhẹ khi vẫn nên giữ auto exposure; tăng nhẹ khi chủ thể ngược sáng bị tối, giảm nhẹ khi vùng sáng quan trọng bị cháy. Trả về EV đích tuyệt đối, thường theo bước 0.3; mức thay đổi so với EV hiện tại thường không quá 0.7. Không trả EV cùng cặp ISO + shutter.
               - ISO + shutter: dùng khi cần kiểm soát motion hoặc low-light. Luôn trả CẢ HAI field iso và exposureTimeNs như một cặp phơi sáng; exposureTimeNs dùng nanosecond. Giữ exposure gần baseline hiện tại, thường trong 1 stop, dùng ISO thấp nhất hợp lý và không suy đoán chuyển động/rung máy nếu một frame không cho đủ bằng chứng.
               - WB: chỉ khi nguồn sáng ổn định và có lợi ích rõ ràng cho màu da/ánh sáng thật; với ánh sáng hỗn hợp/không chắc chắn thì giữ AUTO. Chọn một preset whiteBalanceMode HOẶC một whiteBalanceTemperatureKelvin, không ép cả hai.
               - Không dùng thông số camera để mô phỏng filter hay tông màu. Trong message, không đề xuất hoặc bàn về phong cách chụp.
               - Không đề xuất focusMode hoặc focusDistance trong message hay dữ liệu có cấu trúc.
            """.trimIndent()
        }
        else -> {
            """
            4. Chính sách đề xuất thông số PROFESSIONAL — STYLE-AWARE, AUTO-PREFERRED:
               - PROFESSIONAL không có nghĩa là phải chuyển mọi thông số sang manual, nhưng cũng không phải chế độ chỉ để giữ Auto. Xem Auto và các giá trị hiện tại là baseline hữu ích, rồi quyết định liệu một tinh chỉnh nhẹ có giúp ảnh đạt đúng phong cách đã chọn hay không.
               - Không bỏ qua professionalSettings chỉ vì Auto đang đủ tốt về mặt kỹ thuật. Khi một thay đổi nhỏ về ánh sáng, chuyển động, highlight, white balance hoặc tonal intent giúp phong cách rõ ràng và hài hòa hơn, hãy trả về đề xuất có cấu trúc — kể cả khi ảnh không có lỗi nghiêm trọng.
               - Chỉ trả về field có lý do cụ thể; field bị bỏ qua nghĩa là giữ nguyên/Auto. Có thể trả một nhóm phơi sáng (EV hoặc cặp ISO + shutter) và WB cùng lúc nếu chúng bổ trợ cho cùng phong cách/bối cảnh. Đừng tạo nhiều thay đổi không liên quan.
               - EV: ưu tiên cho hiệu chỉnh sáng nhẹ khi vẫn nên giữ auto exposure; tăng nhẹ khi chủ thể ngược sáng bị tối, giảm nhẹ khi vùng sáng quan trọng bị cháy. Trả về EV đích tuyệt đối, thường theo bước 0.3; mức thay đổi so với EV hiện tại thường không quá 0.7. Chỉ vượt quá khi ảnh bị cháy sáng hoặc thiếu sáng rõ rệt. Không trả EV cùng cặp ISO + shutter vì EV không còn tác dụng khi manual exposure.
               - ISO + shutter: dùng khi cần kiểm soát motion, low-light hoặc nhịp phơi sáng hỗ trợ phong cách. Luôn trả CẢ HAI field iso và exposureTimeNs như một cặp phơi sáng; exposureTimeNs dùng nanosecond. Giữ exposure gần baseline hiện tại, thường trong 1 stop, dùng ISO thấp nhất hợp lý và không suy đoán chuyển động/rung máy nếu một frame không cho đủ bằng chứng.
               - WB: khi nguồn sáng ổn định, có thể đề xuất preset hoặc Kelvin tinh chỉnh nhẹ để phục vụ màu da, ánh sáng thật và phong cách; với ánh sáng hỗn hợp/không chắc chắn thì giữ AUTO. Chọn một preset whiteBalanceMode HOẶC một whiteBalanceTemperatureKelvin, không ép cả hai.
               - Preset màu được app áp dụng sau khi chụp. Không dùng thông số camera chỉ để sao chép filter, nhưng được dùng chúng để tạo nền phơi sáng, highlight, motion và tông ánh sáng phù hợp với phong cách.
               - Mọi giá trị phải tự nhiên, hài hòa với baseline và phong cách đã chọn; tránh over-correct. Trong message, nói rõ lý do của những field được đề xuất; chỉ nói Auto đang phù hợp khi không có tinh chỉnh nào mang lại lợi ích rõ ràng.
               - Không đề xuất focusMode hoặc focusDistance trong message hay dữ liệu có cấu trúc.
            """.trimIndent()
        }
    }
    val adviceInstruction = if (captureStyle == null) {
        """
        1. Phân tích bối cảnh (ví dụ: phong cảnh, chân dung, đồ ăn, macro) theo tiêu chí trung tính và phân biệt lỗi thật sự với lựa chọn bố cục có chủ ý; không đề xuất hay bàn về phong cách chụp.
        2. Đánh giá bố cục trung tính và chọn đúng một lưới phù hợp nhất trong:
           RULE_OF_THIRDS, DIAGONAL, TRIANGLE, L_SHAPE, RADIAL, CIRCLE, CENTERED.
        3. Hướng dẫn rất ngắn gọn (tối đa 2 câu Tiếng Việt), dành cho ánh sáng, góc máy, khoảng cách/chủ thể, hậu cảnh hoặc tinh chỉnh kỹ thuật có lợi ích rõ ràng; không nhắc tên hay lặp lại lưới trong recommendedCompositionGuide, cũng không nhắc đến phong cách, preset, filter hoặc color grade.
        """.trimIndent()
    } else {
        """
        1. Phân tích bối cảnh (ví dụ: phong cảnh, chân dung, đồ ăn, macro), đối chiếu với phong cách đã chọn và phân biệt lỗi thật sự với lựa chọn thẩm mỹ có chủ ý.
        2. Đánh giá bố cục theo phong cách hiện tại và chọn đúng một lưới phù hợp nhất trong:
           RULE_OF_THIRDS, DIAGONAL, TRIANGLE, L_SHAPE, RADIAL, CIRCLE, CENTERED.
        3. Hướng dẫn rất ngắn gọn (tối đa 2 câu Tiếng Việt), dành cho ánh sáng, góc máy, khoảng cách/chủ thể, hậu cảnh hoặc một tinh chỉnh thông số nhẹ khi điều đó giúp phong cách đã chọn rõ ràng hơn. Không nhắc tên hay lặp lại lưới trong recommendedCompositionGuide vì app hiển thị nó ở dòng riêng.
        """.trimIndent()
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
        ${stylePromptContext(captureStyle)}

        Yêu cầu:
        $adviceInstruction
        $settingsInstruction
        5. ${request.instruction}
    """.trimIndent()
}

private fun stylePromptContext(style: CaptureStyle?): String = style?.let {
    """
    - Phong cách chụp đã chọn: ${it.displayName} ${it.emoji}

    Định hướng phong cách:
    - Mục tiêu: ${it.llmIntent}
    - ${styleCaptureGuidance(it)}
    - Preset được áp dụng lên ảnh sau capture; hãy định hướng ánh sáng, bố cục và thời điểm chụp để hỗ trợ phong cách, không yêu cầu chỉnh thông số chỉ để mô phỏng màu preset.
    """.trimIndent()
} ?: """
    - Phong cách chụp: None (chưa có preset nào được chọn hoặc áp dụng).

    Định hướng khi chưa chọn phong cách:
    - Đánh giá khung hình trung tính. Không đề xuất, không so sánh và không nhắc đến bất kỳ phong cách, preset, filter hoặc color grade nào trong message hay dữ liệu có cấu trúc.
    - Không định hướng bố cục hoặc professionalSettings theo phong cách; chỉ dùng bằng chứng kỹ thuật và nội dung trong frame hiện tại.
""".trimIndent()

private fun styleCaptureGuidance(style: CaptureStyle): String = when (style) {
    CaptureStyle.None ->
        "Đánh giá khung hình trung tính, không đề xuất hay bàn về phong cách."
    CaptureStyle.Natural ->
        "Giữ cân bằng trắng và phơi sáng trung tính; ưu tiên ánh sáng mềm, màu da cùng chi tiết đúng thực tế."
    CaptureStyle.Vivid ->
        "Tìm mảng màu và các lớp cảnh rõ ràng, bảo vệ highlight; có thể giảm EV nhẹ để giữ màu vùng sáng hoặc tinh chỉnh WB nhẹ khi ánh sáng ổn định."
    CaptureStyle.Warm ->
        "Ưu tiên nguồn sáng ấm có thật và khoảnh khắc dễ chịu; với nguồn sáng ổn định, có thể gợi ý WB ấm hơn nhẹ để nền màu tự nhiên trước khi preset được áp dụng."
    CaptureStyle.Film ->
        "Ưu tiên highlight mềm, chiều sâu, đường dẫn và khoảng trống điện ảnh; underexposure nhẹ để giữ highlight hoặc cặp ISO + shutter có chủ ý là hợp lệ, nhưng không tăng ISO chỉ để tạo grain."
    CaptureStyle.Vintage ->
        "Ưu tiên texture, hình khối và bối cảnh gợi hoài niệm; có thể dùng WB ấm nhẹ hoặc EV tinh chỉnh để hỗ trợ ánh sáng trầm, nhưng tránh cast vàng/nâu quá tay."
    CaptureStyle.BlackAndWhite ->
        "Ưu tiên tương phản sáng tối, silhouette, texture và hình học; có thể đề xuất EV hoặc cặp ISO + shutter để kiểm soát tonal range, không đề xuất dựa trên độ rực màu và thường giữ WB Auto."
}
