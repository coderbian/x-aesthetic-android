package com.xaesthetic.app.data.remote

import com.xaesthetic.app.data.remote.dto.PreviewHintRequestDto
import com.xaesthetic.app.domain.PreviewHintRequest

object PreviewHintRequestMapper {
    fun toDto(request: PreviewHintRequest): PreviewHintRequestDto = PreviewHintRequestDto(
        lowResImage = request.lowResImage,
        mode = request.mode,
        ratio = request.ratio,
        gridMode = request.gridMode,
        lensZoom = request.lensZoom,
        flashMode = request.flashMode,
        iso = request.iso,
        shutterSpeedNs = request.shutterSpeedNs,
        whiteBalance = request.whiteBalance,
        ev = request.ev,
        focusMode = request.focusMode,
        focusDistance = request.focusDistance,
        targetStyle = request.targetStyle,
    )
}
