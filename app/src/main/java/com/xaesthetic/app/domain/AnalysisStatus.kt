package com.xaesthetic.app.domain

object AnalysisStatus {
    const val IDLE = "idle"
    const val PENDING = "pending"
    const val PREPROCESSING = "preprocessing"
    const val ANALYZING = "analyzing"
    const val SUCCESS = "success"
    const val ERROR = "error"
    const val RETRYING = "retrying"
}

fun PhotoEvaluation?.isSuccessfulAnalysis(): Boolean =
    this?.analysisStatus == AnalysisStatus.SUCCESS

fun PhotoEvaluation?.isAnalysisInProgress(): Boolean =
    this?.analysisStatus in setOf(
        AnalysisStatus.PENDING,
        AnalysisStatus.PREPROCESSING,
        AnalysisStatus.ANALYZING,
        AnalysisStatus.RETRYING,
    )

fun PhotoEvaluation?.isAnalysisPendingOrQueued(): Boolean =
    this?.analysisStatus == AnalysisStatus.PENDING

fun PhotoEvaluation?.isAnalysisFailed(): Boolean =
    this?.analysisStatus == AnalysisStatus.ERROR
