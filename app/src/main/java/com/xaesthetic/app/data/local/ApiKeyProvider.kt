package com.xaesthetic.app.data.local

interface ApiKeyProvider {
    fun getApiKey(): String
    fun saveApiKey(key: String)
}
