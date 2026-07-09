package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.local.LocalPhotoStore
import com.xaesthetic.app.data.remote.dto.PostCaptureAnalysisRequestDto
import com.xaesthetic.app.data.remote.dto.PostCaptureAnalysisResponseDto
import com.xaesthetic.app.presentation.gallery.CategoryTranslator

class RemotePostCaptureAnalysisDataSourceImpl(
    private val geminiClient: GeminiClient,
    private val localPhotoStore: LocalPhotoStore,
) : RemotePostCaptureAnalysisDataSource {
    override suspend fun analyze(request: PostCaptureAnalysisRequestDto): PostCaptureAnalysisResponseDto {
        val meta = request.captureMetadata

        // Get unique categories currently existing in the database (translated)
        val existingCategories = localPhotoStore.getAll()
            .mapNotNull { it.metadata.contextLabel }
            .map { CategoryTranslator.translateCategory(it) }
            .filter { it.isNotBlank() }
            .distinct()

        val categoryPrompt = if (existingCategories.isNotEmpty()) {
            "Các danh mục phân loại hiện tại đang có trong thư viện là: ${existingCategories.joinToString(", ")}. " +
            "Hãy cố gắng gán/phân loại bức ảnh này vào một trong các danh mục hiện tại nêu trên nếu phù hợp. Hãy chú ý chính xác định dạng chữ hoa/thường để tránh trùng lặp. " +
            "Chỉ khi bối cảnh của bức ảnh mới thực sự khác biệt và không thể thuộc vào bất kỳ danh mục hiện tại nào, bạn mới tự xác định một danh mục mới ngắn gọn bằng Tiếng Việt (viết hoa chữ cái đầu)."
        } else {
            "Hãy xác định xem ảnh thuộc loại gì (ví dụ: Chân dung, Phong cảnh, Đồ vật, Món ăn, Tài liệu... hoặc một từ mô tả ngắn bối cảnh khác bằng Tiếng Việt, viết hoa chữ cái đầu)."
        }

        val prompt = """
            Hãy đóng vai là một chuyên gia đánh giá và chấm điểm nhiếp ảnh AI. Hãy phân tích bức ảnh đã chụp này của người dùng và các thông số đi kèm:
            - Chế độ chụp: ${meta.captureMode ?: "Auto"}
            - Tỉ lệ: ${meta.aspectRatio ?: "3:4"}
            - Lưới bố cục: ${meta.compositionGuide ?: "Không"}
            - ISO: ${meta.iso ?: "Auto"}
            - Tốc độ màn trập: ${meta.exposureTimeNs?.let { "${it / 1_000_000}ms" } ?: "Auto"}
            - EV: ${meta.exposureCompensation ?: "0.0"}
            
            Yêu cầu:
            1. Chấm điểm các yếu tố sau (thang điểm chuẩn hóa từ 0.0 đến 1.0, ví dụ: 0.85):
               - Ánh sáng (lightingScore)
               - Bố cục (compositionScore)
               - Chủ thể (subjectScore)
               - Hậu cảnh (backgroundScore)
            2. Viết 1 câu nhận xét chung cực kỳ ngắn gọn, súc tích bằng Tiếng Việt (shortComment).
            3. Nhận xét chi tiết đầy đủ, chỉ ra ưu điểm và nhược điểm về ánh sáng, bố cục, tiêu cự bằng Tiếng Việt (detailedComment).
            4. Đưa ra 1 gợi ý hành động cụ thể để người dùng chụp tốt hơn vào lần sau (mainSuggestion).
            5. Phân loại bối cảnh/loại ảnh (contextLabel) dựa trên chỉ dẫn sau:
               $categoryPrompt
        """.trimIndent()
        
        return geminiClient.requestPostCaptureAnalysis(request.image, prompt)
    }
}
