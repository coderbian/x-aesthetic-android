package com.xaesthetic.app.service.analysis

import com.xaesthetic.app.data.local.LocalPhotoStore
import com.xaesthetic.app.domain.AnalysisJob
import com.xaesthetic.app.domain.AnalysisJobRepository
import com.xaesthetic.app.domain.AnalysisJobStatus
import com.xaesthetic.app.domain.AnalysisStatus
import com.xaesthetic.app.domain.CapturedPhoto
import com.xaesthetic.app.domain.PhotoEvaluation
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant

class AnalysisQueueManager(
    private val localPhotoStore: LocalPhotoStore,
    private val analysisJobRepository: AnalysisJobRepository,
    private val analysisCoordinator: PostCaptureAnalysisCoordinator,
    private val maxRetries: Int = 2,
) {
    private val mutex = Mutex()
    private val inMemoryQueue = ArrayDeque<String>()
    private var isProcessing = false

    suspend fun enqueue(photoId: String, onUpdated: suspend () -> Unit = {}) {
        ensureJob(photoId)
        mutex.withLock {
            if (photoId !in inMemoryQueue) {
                inMemoryQueue.addLast(photoId)
            }
        }
        processQueue(onUpdated)
    }

    suspend fun retry(photoId: String, onUpdated: suspend () -> Unit = {}) {
        val job = analysisJobRepository.prepareForRetry(photoId) ?: return
        val photo = localPhotoStore.getAll().find { it.id == photoId } ?: return
        localPhotoStore.save(
            photo.copy(
                evaluation = PhotoEvaluation(
                    analysisStatus = AnalysisStatus.PENDING,
                    shortComment = "Đang chờ phân tích lại…",
                ),
            ),
        )
        onUpdated()
        mutex.withLock {
            if (job.photoId !in inMemoryQueue) {
                inMemoryQueue.addLast(job.photoId)
            }
        }
        processQueue(onUpdated)
    }

    suspend fun cancel(photoId: String) {
        mutex.withLock {
            inMemoryQueue.remove(photoId)
        }
        analysisJobRepository.deleteByPhotoId(photoId)
    }

    suspend fun resumePendingJobs(onUpdated: suspend () -> Unit = {}) {
        analysisJobRepository.resetRunningToPending()

        localPhotoStore.getAll()
            .filter { it.evaluation?.analysisStatus == AnalysisStatus.PENDING }
            .forEach { photo ->
                if (analysisJobRepository.getByPhotoId(photo.id) == null) {
                    analysisJobRepository.createJob(photo.id)
                }
            }

        val pendingJobs = analysisJobRepository.getByStatus(AnalysisJobStatus.PENDING)
        mutex.withLock {
            pendingJobs.forEach { job ->
                if (job.photoId !in inMemoryQueue) {
                    inMemoryQueue.addLast(job.photoId)
                }
            }
        }
        processQueue(onUpdated)
    }

    suspend fun processQueue(onUpdated: suspend () -> Unit = {}) {
        val shouldStart = mutex.withLock {
            if (isProcessing) {
                false
            } else {
                isProcessing = true
                true
            }
        }
        if (!shouldStart) return

        try {
            while (true) {
                val photoId = mutex.withLock { inMemoryQueue.removeFirstOrNull() } ?: break
                processJob(photoId, onUpdated)
            }
        } finally {
            mutex.withLock { isProcessing = false }
        }
    }

    private suspend fun ensureJob(photoId: String): AnalysisJob =
        analysisJobRepository.getByPhotoId(photoId)
            ?: analysisJobRepository.createJob(photoId)

    private suspend fun processJob(photoId: String, onUpdated: suspend () -> Unit) {
        val photo = localPhotoStore.getAll().find { it.id == photoId } ?: return
        if (photo.evaluation?.analysisStatus == AnalysisStatus.SUCCESS) {
            markJobSuccess(photoId)
            return
        }

        var job = analysisJobRepository.getByPhotoId(photoId) ?: ensureJob(photoId)
        if (job.status == AnalysisJobStatus.RUNNING) return

        job = updateJob(job, AnalysisJobStatus.RUNNING)
        markPhotoAnalyzing(photo)
        onUpdated()

        try {
            val evaluation = analysisCoordinator.analyze(photo)
            localPhotoStore.save(photo.copy(evaluation = evaluation))
            updateJob(job, AnalysisJobStatus.SUCCESS)
        } catch (error: Exception) {
            val message = error.message ?: "Phân tích thất bại."
            val failedJob = updateJob(
                job.copy(
                    retryCount = job.retryCount + 1,
                    errorMessage = message,
                ),
                AnalysisJobStatus.ERROR,
            )
            localPhotoStore.save(
                photo.copy(
                    evaluation = PhotoEvaluation(
                        analysisStatus = AnalysisStatus.ERROR,
                        shortComment = if (failedJob.retryCount >= maxRetries) {
                            "Phân tích thất bại. Chạm Thử lại để phân tích lại."
                        } else {
                            "Phân tích thất bại. Đang thử lại sau…"
                        },
                    ),
                ),
            )
            onUpdated()

            if (failedJob.retryCount < maxRetries) {
                mutex.withLock {
                    if (photoId !in inMemoryQueue) {
                        inMemoryQueue.addLast(photoId)
                    }
                }
                updateJob(failedJob, AnalysisJobStatus.PENDING)
            }
            return
        }
        onUpdated()
    }

    private suspend fun markPhotoAnalyzing(photo: CapturedPhoto) {
        localPhotoStore.save(
            photo.copy(
                evaluation = (photo.evaluation ?: PhotoEvaluation()).copy(
                    analysisStatus = AnalysisStatus.ANALYZING,
                ),
            ),
        )
    }

    private suspend fun markJobSuccess(photoId: String) {
        val job = analysisJobRepository.getByPhotoId(photoId) ?: return
        updateJob(job, AnalysisJobStatus.SUCCESS)
    }

    private suspend fun updateJob(job: AnalysisJob, status: AnalysisJobStatus): AnalysisJob {
        val updated = job.copy(status = status, updatedAt = Instant.now())
        analysisJobRepository.save(updated)
        return updated
    }
}
