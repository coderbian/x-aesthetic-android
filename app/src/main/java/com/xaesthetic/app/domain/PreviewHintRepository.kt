package com.xaesthetic.app.domain

interface PreviewHintRepository {
    suspend fun requestHint(request: PreviewHintRequest): PreviewHintResult
}
