package com.xaesthetic.app.data.remote.dto

object AnalysisApiInstructions {
    const val PREVIEW_HINT =
        "Return only 2-3 short actionable sentences. Do not include scores, ratings, or factor breakdowns."

    const val POST_CAPTURE_ANALYSIS =
        "Return overallScore and factor scores, shortComment, detailedComment, and mainSuggestion."
}
