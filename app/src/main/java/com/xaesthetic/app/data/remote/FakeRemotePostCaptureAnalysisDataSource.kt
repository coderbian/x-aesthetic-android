package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PostCaptureAnalysisRequestDto
import com.xaesthetic.app.data.remote.dto.PostCaptureAnalysisResponseDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.absoluteValue
import kotlin.random.Random

class FakeRemotePostCaptureAnalysisDataSource(
    private val simulateError: Boolean = false,
) : RemotePostCaptureAnalysisDataSource {

    override suspend fun analyze(request: PostCaptureAnalysisRequestDto): PostCaptureAnalysisResponseDto =
        withContext(Dispatchers.IO) {
            if (simulateError || request.captureMetadata.captureMode == "FAKE_ERROR") {
                throw AnalysisException("Phân tích giả lập thất bại. Vui lòng thử lại.")
            }

            delay(Random.nextLong(1000, 2001))

            val seed = request.photoId.hashCode().absoluteValue
            val random = Random(seed)

            val overall = 6.5f + random.nextFloat() * 2.5f
            val lighting = 0.6f + random.nextFloat() * 0.35f
            val composition = 0.55f + random.nextFloat() * 0.4f
            val subject = 0.58f + random.nextFloat() * 0.37f
            val background = 0.5f + random.nextFloat() * 0.42f

            PostCaptureAnalysisResponseDto(
                overallScore = overall,
                lightingScore = lighting,
                compositionScore = composition,
                subjectScore = subject,
                backgroundScore = background,
                shortComment = "Ảnh có bố cục ổn định và ánh sáng khá hài hòa.",
                detailedComment = "Chủ thể được đặt ở vị trí cân đối trong khung hình. " +
                    "Ánh sáng phân bổ đều giúp tôn chi tiết mà không bị cháy sáng. " +
                    "Hậu cảnh không quá rối, tạo cảm giác gọn gàng. " +
                    "Có thể cải thiện thêm bằng cách thử góc chụp thấp hơn.",
                mainSuggestion = "Thử hạ góc máy xuống một chút để tăng chiều sâu cho bức ảnh.",
                provider = "fake",
            )
        }
}
