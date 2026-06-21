package com.norvek.dev.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appSettingsStore: DataStore<Preferences> by preferencesDataStore(name = "norvek_settings")

class AppSettingsDataStore(private val context: Context) {

    companion object {
        private val LIBRARY_PATH = stringPreferencesKey("library_path")
        private val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        private val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
        private val AI_ENABLED = booleanPreferencesKey("ai_enabled")
    }

    val libraryPath: Flow<String> = context.appSettingsStore.data.map { prefs ->
        prefs[LIBRARY_PATH] ?: "/Documents/Norvek"
    }

    val keepScreenOn: Flow<Boolean> = context.appSettingsStore.data.map { prefs ->
        prefs[KEEP_SCREEN_ON] ?: true
    }

    val aiEnabled: Flow<Boolean> = context.appSettingsStore.data.map { prefs ->
        prefs[AI_ENABLED] ?: true
    }

    val geminiApiKey: Flow<String> = context.appSettingsStore.data.map { prefs ->
        prefs[GEMINI_API_KEY] ?: ""
    }

    suspend fun saveLibraryPath(path: String) {
        context.appSettingsStore.edit { prefs -> prefs[LIBRARY_PATH] = path }
    }

    suspend fun saveKeepScreenOn(enabled: Boolean) {
        context.appSettingsStore.edit { prefs -> prefs[KEEP_SCREEN_ON] = enabled }
    }

    suspend fun saveAiEnabled(enabled: Boolean) {
        context.appSettingsStore.edit { prefs -> prefs[AI_ENABLED] = enabled }
    }

    suspend fun saveGeminiApiKey(key: String) {
        context.appSettingsStore.edit { prefs -> prefs[GEMINI_API_KEY] = key }
    }
}
