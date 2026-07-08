package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PreviewHintRequestDto
import com.xaesthetic.app.data.remote.dto.PreviewHintResponseDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.random.Random

class FakeRemotePreviewHintDataSource(
    private val simulateError: Boolean = false,
) : RemotePreviewHintDataSource {

    override suspend fun requestHint(request: PreviewHintRequestDto): PreviewHintResponseDto =
        withContext(Dispatchers.IO) {
            if (simulateError || request.mode == FAKE_ERROR_MODE) {
                throw PreviewHintException("Không thể lấy gợi ý AI. Vui lòng thử lại.")
            }

            delay(Random.nextLong(1000, 2001))

            buildHint(request)
        }

    private fun buildHint(request: PreviewHintRequestDto): PreviewHintResponseDto {
        val exposureHint = exposureHintIfNeeded(request)
        if (exposureHint != null) return exposureHint

        val compositionHint = compositionHintIfNeeded(request)
        if (compositionHint != null) return compositionHint

        val focusHint = focusHintIfNeeded(request)
        if (focusHint != null) return focusHint

        return defaultHint(request)
    }

    private fun exposureHintIfNeeded(request: PreviewHintRequestDto): PreviewHintResponseDto? {
        val iso = request.iso ?: return null
        val shutterNs = request.shutterSpeedNs
        val isPro = request.mode.equals("PROFESSIONAL", ignoreCase = true)

        if (isPro && iso < 400 && shutterNs != null && shutterNs < FAST_SHUTTER_NS) {
            return PreviewHintResponseDto(
                message = "Khung hình đang hơi tối với ISO thấp và tốc độ màn trập nhanh. " +
                    "Thử tăng ISO lên một nấc hoặc giảm tốc độ màn trập để sáng hơn. " +
                    "Giữ máy ổn định nếu bạn chọn tốc chậm hơn.",
                category = "exposure",
                confidence = 0.82f,
            )
        }

        if (iso > 1600) {
            return PreviewHintResponseDto(
                message = "ISO đang khá cao, ảnh có thể nhiễu hạt nếu chụp ngay. " +
                    "Tìm thêm ánh sáng tự nhiên hoặc bật flash nếu phù hợp. " +
                    "Nếu ở PROFESSIONAL, thử giảm ISO và tăng thời gian phơi sáng một chút.",
                category = "exposure",
                confidence = 0.78f,
            )
        }

        if (request.ev != null && request.ev < -1f) {
            return PreviewHintResponseDto(
                message = "EV đang thiên về tối, chủ thể có thể bị underexpose. " +
                    "Thử tăng bù sáng hoặc di chuyển gần nguồn sáng hơn. " +
                    "Kiểm tra lại vùng sáng tối trước khi chụp.",
                category = "exposure",
                confidence = 0.75f,
            )
        }

        return null
    }

    private fun compositionHintIfNeeded(request: PreviewHintRequestDto): PreviewHintResponseDto? {
        val grid = request.gridMode?.lowercase() ?: return null

        if (grid.contains("third") || grid.contains("rule")) {
            return PreviewHintResponseDto(
                message = "Bạn đang dùng lưới tam phân — thử đặt chủ thể giao với một điểm lưới. " +
                    "Để thêm khoảng trống về phía nhìn của chủ thể sẽ tự nhiên hơn. " +
                    "Giữ đường chân trời ngang nếu có để khung hình cân bằng.",
                category = "composition",
                confidence = 0.8f,
            )
        }

        if (grid.contains("golden")) {
            return PreviewHintResponseDto(
                message = "Lưới tỷ lệ vàng giúp bố cục hài hòa — đặt điểm nhấn gần đường spiral. " +
                    "Tránh để chủ thể quá sát mép khung. " +
                    "Thử lùi một bước để có thêm không gian thở quanh chủ thể.",
                category = "composition",
                confidence = 0.77f,
            )
        }

        return null
    }

    private fun focusHintIfNeeded(request: PreviewHintRequestDto): PreviewHintResponseDto? {
        val focusMode = request.focusMode?.uppercase() ?: return null

        if (focusMode.contains("MANUAL") && request.focusDistance != null && request.focusDistance > 0.8f) {
            return PreviewHintResponseDto(
                message = "Focus manual đang hướng xa — kiểm tra xem chủ thể có nằm trong vùng nét không. " +
                    "Thử AF-C nếu chủ thể di chuyển, hoặc tinh chỉnh khoảng cách focus. " +
                    "Chạm vào preview để đặt điểm lấy nét nhanh hơn.",
                category = "focus",
                confidence = 0.74f,
            )
        }

        return null
    }

    private fun defaultHint(request: PreviewHintRequestDto): PreviewHintResponseDto {
        val modeLabel = when {
            request.mode.equals("PROFESSIONAL", ignoreCase = true) -> "PROFESSIONAL"
            else -> "AUTO"
        }
        val styleNote = request.targetStyle?.let { " Phong cách mục tiêu: $it." } ?: ""

        return PreviewHintResponseDto(
            message = "Khung hình $modeLabel trông ổn để chụp — quan sát ánh sáng trên chủ thể trước khi bấm màn trập. " +
                "Thử căn chủ thể lệch nhẹ khỏi tâm để bố cục sinh động hơn.$styleNote " +
                "Giữ máy ổn định và kiểm tra hậu cảnh không quá rối.",
            category = "lighting",
            confidence = 0.7f,
        )
    }

    companion object {
        const val FAKE_ERROR_MODE = "FAKE_ERROR"
        private const val FAST_SHUTTER_NS = 4_000_000L // ~1/250s
    }
}
