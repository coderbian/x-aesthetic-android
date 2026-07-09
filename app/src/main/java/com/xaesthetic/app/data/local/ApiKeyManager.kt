package com.xaesthetic.app.data.local

import android.content.Context

class ApiKeyManager(context: Context) : ApiKeyProvider {
    private val prefs = context.getSharedPreferences("xaesthetic_settings", Context.MODE_PRIVATE)

    override fun getApiKey(): String {
        return prefs.getString("gemini_api_key", DEFAULT_KEY) ?: DEFAULT_KEY
    }

    override fun saveApiKey(key: String) {
        prefs.edit().putString("gemini_api_key", key.trim()).apply()
    }

    companion object {
        const val DEFAULT_KEY = ""
    }
}
