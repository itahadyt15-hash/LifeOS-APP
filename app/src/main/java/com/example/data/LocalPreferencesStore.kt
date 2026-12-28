package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lifeOsPrefsDataStore by preferencesDataStore(name = "lifeos_local_prefs")

data class LocalDisplayPrefs(
    val darkMode: Boolean = true,
    val languageCode: String = "en",
    val useHebrewRtl: Boolean = false,
    val reducedMotion: Boolean = false,
)

class LocalPreferencesStore(private val context: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val USE_HEBREW_RTL = booleanPreferencesKey("use_hebrew_rtl")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
    }

    val prefsFlow: Flow<LocalDisplayPrefs> = context.lifeOsPrefsDataStore.data.map { prefs ->
        val legacyHebrew = prefs[Keys.USE_HEBREW_RTL] ?: false
        val code = prefs[Keys.LANGUAGE_CODE]?.takeIf { it.isNotBlank() }
            ?: if (legacyHebrew) "he" else "en"
        LocalDisplayPrefs(
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            languageCode = code,
            useHebrewRtl = code == "he",
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.lifeOsPrefsDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setLanguageCode(code: String) {
        context.lifeOsPrefsDataStore.edit {
            it[Keys.LANGUAGE_CODE] = code
            it[Keys.USE_HEBREW_RTL] = (code == "he")
        }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.lifeOsPrefsDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }
}
