package com.xaesthetic.app.presentation.camera

import com.xaesthetic.app.domain.PreviewHintResult

sealed interface PreviewHintUiState {
    data object Idle : PreviewHintUiState
    data object Requesting : PreviewHintUiState
    data class Success(val result: PreviewHintResult) : PreviewHintUiState
    data class Error(val message: String) : PreviewHintUiState
}
