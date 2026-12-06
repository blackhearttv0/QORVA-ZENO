package com.qorva.zeno.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "zeno_prefs")

@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    val geminiApiKeyFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.GEMINI_API_KEY]?.takeIf { it.isNotBlank() }
    }

    val onboardingDoneFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_DONE] ?: false
    }

    suspend fun setGeminiApiKey(value: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GEMINI_API_KEY] = value.trim()
        }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = done
        }
    }

    suspend fun clearGeminiApiKey() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.GEMINI_API_KEY)
        }
    }
}
