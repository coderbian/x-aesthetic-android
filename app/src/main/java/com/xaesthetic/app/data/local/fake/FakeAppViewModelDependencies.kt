package com.xaesthetic.app.data.local.fake

import com.xaesthetic.app.data.local.LocalPhotoStore
import com.xaesthetic.app.domain.AnalysisJobRepository
import com.xaesthetic.app.service.analysis.AnalysisQueueManager
import com.xaesthetic.app.service.analysis.PostCaptureAnalysisCoordinator

fun createFakeAnalysisQueueManager(
    photoStore: LocalPhotoStore = FakeLocalPhotoStore(),
    jobRepository: AnalysisJobRepository = FakeAnalysisJobRepository(),
    shouldFail: Boolean = false,
): AnalysisQueueManager {
    return AnalysisQueueManager(
        localPhotoStore = photoStore,
        analysisJobRepository = jobRepository,
        analysisCoordinator = createFakeAnalysisCoordinator(
            photoStore = photoStore,
            shouldFail = shouldFail,
        ),
    )
}

fun createFakeAppViewModelDependencies(
    photoStore: LocalPhotoStore = FakeLocalPhotoStore(),
    jobRepository: AnalysisJobRepository = FakeAnalysisJobRepository(),
    shouldFail: Boolean = false,
): FakeAppViewModelDependencies {
    val coordinator = createFakeAnalysisCoordinator(photoStore, shouldFail)
    return FakeAppViewModelDependencies(
        localPhotoStore = photoStore,
        analysisJobRepository = jobRepository,
        analysisCoordinator = coordinator,
        analysisQueueManager = AnalysisQueueManager(
            localPhotoStore = photoStore,
            analysisJobRepository = jobRepository,
            analysisCoordinator = coordinator,
        ),
        dashboardProgressRepository = FakeDashboardProgressRepository(photoStore),
    )
}

data class FakeAppViewModelDependencies(
    val localPhotoStore: LocalPhotoStore,
    val analysisJobRepository: AnalysisJobRepository,
    val analysisCoordinator: PostCaptureAnalysisCoordinator,
    val analysisQueueManager: AnalysisQueueManager,
    val dashboardProgressRepository: FakeDashboardProgressRepository,
)
