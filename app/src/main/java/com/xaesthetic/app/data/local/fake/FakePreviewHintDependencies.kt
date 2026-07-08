package com.xaesthetic.app.data.local.fake

import com.xaesthetic.app.data.remote.FakeRemotePreviewHintDataSource
import com.xaesthetic.app.data.remote.PreviewHintRepositoryImpl
import com.xaesthetic.app.domain.PreviewHintRepository
import com.xaesthetic.app.domain.PreviewHintRequest
import com.xaesthetic.app.domain.PreviewHintResult
import com.xaesthetic.app.domain.PreviewHintSnapshot
import com.xaesthetic.app.service.analysis.PreviewHintCoordinator
import com.xaesthetic.app.service.image.PreviewHintPreprocessor

class FakePreviewHintPreprocessor : PreviewHintPreprocessor {
    override suspend fun prepare(snapshot: PreviewHintSnapshot): PreviewHintRequest {
        return PreviewHintRequest.fromSnapshot(snapshot).copy(lowResImage = snapshot.sourceImagePath)
    }
}

class FakePreviewHintRepository(
    private val result: PreviewHintResult = PreviewHintResult(
        message = "Gợi ý giả lập: căn chủ thể theo lưới tam phân. Giữ ánh sáng mềm phía trước.",
        category = com.xaesthetic.app.domain.PreviewHintCategory.COMPOSITION,
        confidence = 0.8f,
    ),
    private val shouldFail: Boolean = false,
) : PreviewHintRepository {
    override suspend fun requestHint(request: PreviewHintRequest): PreviewHintResult {
        if (shouldFail) {
            throw com.xaesthetic.app.data.remote.PreviewHintException("Fake preview hint failure")
        }
        return result
    }
}

fun createFakePreviewHintCoordinator(
    shouldFail: Boolean = false,
): PreviewHintCoordinator {
    return PreviewHintCoordinator(
        preprocessor = FakePreviewHintPreprocessor(),
        previewHintRepository = PreviewHintRepositoryImpl(
            remote = FakeRemotePreviewHintDataSource(simulateError = shouldFail),
        ),
    )
}
