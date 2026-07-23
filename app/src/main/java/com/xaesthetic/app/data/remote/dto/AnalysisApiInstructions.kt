package com.xaesthetic.app.data.remote.dto

object AnalysisApiInstructions {
    const val PREVIEW_HINT =
        "Orient the advice and composition to the selected capture style only when one is provided. Otherwise keep advice neutral and do not mention or recommend styles, presets, filters, or color grades. Return at most 2 short actionable sentences, a recommended composition guide, and, only in " +
            "PROFESSIONAL mode, restrained structured camera settings when they improve the technical result or selected style. " +
            "Do not repeat or name the recommended composition guide in the message because the app renders it separately. " +
            "Prefer Auto when it already serves the scene or selected style, but do not suppress a modest useful recommendation only because Auto is technically acceptable. " +
            "Do not include scores, ratings, or factor breakdowns."

    const val POST_CAPTURE_ANALYSIS =
        "Return lightingScore, compositionScore, subjectScore, and backgroundScore (0–1 each), " +
            "plus style-aware shortComment, detailedComment, and mainSuggestion."
}
