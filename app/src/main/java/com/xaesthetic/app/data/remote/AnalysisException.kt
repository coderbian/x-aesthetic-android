package com.xaesthetic.app.data.remote

class AnalysisException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)
