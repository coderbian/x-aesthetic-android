package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PreviewHintRequestDto
import com.xaesthetic.app.data.remote.dto.PreviewProfessionalSettingsDto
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

            buildHint(request).copy(
                recommendedCompositionGuide = recommendedCompositionGuide(request),
                professionalSettings = professionalSettings(request),
            )
        }

    private fun buildHint(request: PreviewHintRequestDto): PreviewHintResponseDto {
        val exposureHint = exposureHintIfNeeded(request)
        if (exposureHint != null) return exposureHint

        val compositionHint = compositionHintIfNeeded(request)
        if (compositionHint != null) return compositionHint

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

    private fun recommendedCompositionGuide(request: PreviewHintRequestDto): String = when {
        request.gridMode?.contains("diagonal", ignoreCase = true) == true -> "DIAGONAL"
        request.gridMode?.contains("center", ignoreCase = true) == true -> "CENTERED"
        else -> "RULE_OF_THIRDS"
    }

    private fun professionalSettings(request: PreviewHintRequestDto): PreviewProfessionalSettingsDto? {
        if (!request.mode.equals("PROFESSIONAL", ignoreCase = true)) return null

        val currentIso = request.iso ?: 200
        val currentShutter = request.shutterSpeedNs ?: 8_000_000L
        return PreviewProfessionalSettingsDto(
            iso = when {
                currentIso < 400 && currentShutter < FAST_SHUTTER_NS -> 400
                currentIso > 1600 -> 800
                else -> currentIso
            },
            exposureTimeNs = when {
                currentIso < 400 && currentShutter < FAST_SHUTTER_NS -> 8_000_000L
                else -> currentShutter
            },
            whiteBalanceMode = "DAYLIGHT",
            whiteBalanceTemperatureKelvin = 5200,
            exposureCompensation = request.ev?.coerceIn(-1f, 1f) ?: 0f,
        )
    }

    companion object {
        const val FAKE_ERROR_MODE = "FAKE_ERROR"
        private const val FAST_SHUTTER_NS = 4_000_000L // ~1/250s
    }
}
