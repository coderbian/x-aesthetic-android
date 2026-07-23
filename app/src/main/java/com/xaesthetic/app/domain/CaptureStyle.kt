package com.xaesthetic.app.domain

enum class CaptureStyle(
    val displayName: String,
    val emoji: String,
    val description: String,
    val llmIntent: String,
) {
    None(
        displayName = "None",
        emoji = "",
        description = "Không áp preset",
        llmIntent = "Chưa có phong cách được chọn. Đánh giá khung hình trung tính, không đề xuất phong cách.",
    ),
    Natural(
        displayName = "Natural",
        emoji = "🌿",
        description = "Màu gốc, trung thực",
        llmIntent = "Ưu tiên màu trung tính, da và ánh sáng chân thực; không tạo cảm giác xử lý quá tay.",
    ),
    Vivid(
        displayName = "Vivid",
        emoji = "🌈",
        description = "Màu nổi bật cho phong cảnh, du lịch",
        llmIntent = "Ưu tiên chủ thể có mảng màu rõ, ánh sáng sạch và highlight được bảo toàn để màu rực nhưng không gắt.",
    ),
    Warm(
        displayName = "Warm",
        emoji = "☀️",
        description = "Tông vàng ấm, dễ chịu",
        llmIntent = "Ưu tiên ánh sáng ấm tự nhiên và cảm giác gần gũi; giữ màu da hợp lý, không đẩy vàng quá mức.",
    ),
    Film(
        displayName = "Film",
        emoji = "🎞️",
        description = "Hạt nhẹ, màu điện ảnh",
        llmIntent = "Ưu tiên ánh sáng có chiều sâu, highlight mềm và bố cục điện ảnh; chấp nhận hạt nhẹ có chủ ý.",
    ),
    Vintage(
        displayName = "Vintage",
        emoji = "📷",
        description = "Hoài cổ, ngả vàng nâu",
        llmIntent = "Ưu tiên bối cảnh, chất liệu và ánh sáng gợi hoài niệm; tông ấm trầm là chủ ý nhưng vẫn giữ chi tiết quan trọng.",
    ),
    BlackAndWhite(
        displayName = "Black & White",
        emoji = "◐",
        description = "Đơn sắc, nhấn ánh sáng và bố cục",
        llmIntent = "Bỏ qua độ rực màu và ưu tiên tương phản sáng tối, hình khối, texture cùng bố cục rõ ràng.",
    );

    val isNone: Boolean
        get() = this == None

    companion object {
        fun fromValue(value: String?): CaptureStyle {
            if (value.isNullOrBlank()) return None
            return entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                    it.displayName.equals(value, ignoreCase = true)
            } ?: None
        }
    }
}
