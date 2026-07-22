package com.xaesthetic.app.data.local

import android.content.Context
import com.xaesthetic.app.BuildConfig

class ApiKeyManager(context: Context) : ApiKeyProvider {
    private val prefs = context.getSharedPreferences("xaesthetic_settings", Context.MODE_PRIVATE)

    override fun getApiKey(): String {
        return prefs.getString("gemini_api_key", DEFAULT_KEY) ?: DEFAULT_KEY
    }

    override fun saveApiKey(key: String) {
        prefs.edit().putString("gemini_api_key", key.trim()).apply()
    }

    companion object {
        val DEFAULT_KEY: String = BuildConfig.GEMINI_API_KEY
    }
}
