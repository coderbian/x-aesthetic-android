package com.xaesthetic.app.data.remote.dto

object AnalysisApiInstructions {
    const val PREVIEW_HINT =
        "Return 2-3 short actionable sentences, a recommended composition guide, and, only in " +
            "PROFESSIONAL mode, structured camera settings. Do not include scores, ratings, or factor breakdowns."

    const val POST_CAPTURE_ANALYSIS =
        "Return lightingScore, compositionScore, subjectScore, and backgroundScore (0–1 each), " +
            "plus shortComment, detailedComment, and mainSuggestion."
}
