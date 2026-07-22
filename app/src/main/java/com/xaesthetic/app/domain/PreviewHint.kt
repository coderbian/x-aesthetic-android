package com.xaesthetic.app.domain

enum class PreviewHintCategory {
    LIGHTING,
    COMPOSITION,
    EXPOSURE,
    FOCUS,
    BACKGROUND,
}

/**
 * Raw preview frame + live metadata before downscale/compress.
 * Used only inside [com.xaesthetic.app.service.image.PreviewHintPreprocessor].
 */
data class PreviewHintSnapshot(
    val sourceImagePath: String,
    val mode: String? = null,
    val ratio: String? = null,
    val gridMode: String? = null,
    val lensZoom: String? = null,
    val flashMode: String? = null,
    val iso: Int? = null,
    val shutterSpeedNs: Long? = null,
    val whiteBalance: String? = null,
    val ev: Float? = null,
    val focusMode: String? = null,
    val focusDistance: Float? = null,
    val targetStyle: String? = null,
) {
    companion object {
        fun fromCaptureMetadata(
            sourceImagePath: String,
            metadata: CaptureMetadata,
            targetStyle: String? = null,
        ): PreviewHintSnapshot = PreviewHintSnapshot(
            sourceImagePath = sourceImagePath,
            mode = metadata.captureMode,
            ratio = metadata.aspectRatio,
            gridMode = metadata.compositionGuide,
            lensZoom = metadata.lensZoom,
            flashMode = metadata.flashMode,
            iso = metadata.iso,
            shutterSpeedNs = metadata.exposureTimeNs,
            whiteBalance = metadata.whiteBalanceMode,
            ev = metadata.exposureCompensation,
            focusMode = metadata.focusMode,
            focusDistance = metadata.focusDistance,
            targetStyle = targetStyle,
        )
    }
}

/**
 * Wire-ready preview hint request after preprocessing.
 * Never persisted to Room.
 */
data class PreviewHintRequest(
    val lowResImage: String,
    val mode: String? = null,
    val ratio: String? = null,
    val gridMode: String? = null,
    val lensZoom: String? = null,
    val flashMode: String? = null,
    val iso: Int? = null,
    val shutterSpeedNs: Long? = null,
    val whiteBalance: String? = null,
    val ev: Float? = null,
    val focusMode: String? = null,
    val focusDistance: Float? = null,
    val targetStyle: String? = null,
) {
    companion object {
        fun fromSnapshot(snapshot: PreviewHintSnapshot): PreviewHintRequest = PreviewHintRequest(
            lowResImage = snapshot.sourceImagePath,
            mode = snapshot.mode,
            ratio = snapshot.ratio,
            gridMode = snapshot.gridMode,
            lensZoom = snapshot.lensZoom,
            flashMode = snapshot.flashMode,
            iso = snapshot.iso,
            shutterSpeedNs = snapshot.shutterSpeedNs,
            whiteBalance = snapshot.whiteBalance,
            ev = snapshot.ev,
            focusMode = snapshot.focusMode,
            focusDistance = snapshot.focusDistance,
            targetStyle = snapshot.targetStyle,
        )
    }
}

data class PreviewHintResult(
    val message: String,
    val category: PreviewHintCategory? = null,
    val confidence: Float? = null,
    val recommendedCompositionGuide: PreviewCompositionGuide? = null,
    val professionalSettings: PreviewProfessionalSettings? = null,
)

enum class PreviewCompositionGuide {
    RULE_OF_THIRDS,
    DIAGONAL,
    TRIANGLE,
    L_SHAPE,
    RADIAL,
    CIRCLE,
    CENTERED,
}

/**
 * Structured, ephemeral camera settings proposed by the preview AI.
 * Values are validated against the active camera capabilities before being applied.
 */
data class PreviewProfessionalSettings(
    val iso: Int? = null,
    val exposureTimeNs: Long? = null,
    val whiteBalanceMode: WhiteBalanceMode? = null,
    val whiteBalanceTemperatureKelvin: Int? = null,
    val exposureCompensation: Float? = null,
) {
    val hasAnyValue: Boolean
        get() = iso != null ||
            exposureTimeNs != null ||
            whiteBalanceMode != null ||
            whiteBalanceTemperatureKelvin != null ||
            exposureCompensation != null
}
