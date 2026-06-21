package com.norvek.dev.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.norvek.dev.domain.model.RecentFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "norvek_storage")

class FileRepositoryImpl(private val context: Context) {

    private val RECENT_FILES_KEY = stringPreferencesKey("recent_files_list")

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    // 🔹 Obtener nombre real del archivo desde el Uri
    private fun getFileNameFromUri(uri: Uri): String {
        var name = "unknown"

        val cursor = context.contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )

        cursor?.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (it.moveToFirst() && nameIndex != -1) {
                name = it.getString(nameIndex)
            }
        }

        return name
    }

    // 🔹 Flow base
    private val allFilesFlow: Flow<List<RecentFile>> = context.dataStore.data
        .map { preferences ->
            val raw = preferences[RECENT_FILES_KEY] ?: return@map emptyList()
            runCatching {
                json.decodeFromString<List<RecentFile>>(raw)
            }.getOrElse { emptyList() }
        }

    // 🔹 Públicos
    fun getRecentFiles(): Flow<List<RecentFile>> =
        allFilesFlow.map { it.sortedByDescending { file -> file.timestamp } }

    fun getFavoriteFiles(): Flow<List<RecentFile>> =
        allFilesFlow.map { list ->
            list.filter { it.isFavorite }
                .sortedByDescending { it.timestamp }
        }

    // 🔥 AQUÍ está el fix importante
    suspend fun addFile(uriString: String, pageCount: Int = 0) {
        val uri = Uri.parse(uriString)

        // Persist permission
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }

        // 👉 Obtener nombre real correctamente
        val realName = getFileNameFromUri(uri)

        val currentList = allFilesFlow.first()
        val existing = currentList.find { it.uri == uriString }

        val newFile = RecentFile(
            uri = uriString,
            name = realName,
            pageCount = pageCount,
            isFavorite = existing?.isFavorite ?: false,
            timestamp = System.currentTimeMillis()
        )

        val updated = (listOf(newFile) + currentList.filterNot { it.uri == uriString })
            .take(50)

        saveList(updated)
    }

    suspend fun toggleFavorite(uri: String) {
        val currentList = allFilesFlow.first()
        val updated = currentList.map {
            if (it.uri == uri) it.copy(isFavorite = !it.isFavorite) else it
        }
        saveList(updated)
    }

    suspend fun removeFile(uri: String) {
        val currentList = allFilesFlow.first()
        saveList(currentList.filterNot { it.uri == uri })
    }

    suspend fun clearAll() {
        saveList(emptyList())
    }

    private suspend fun saveList(list: List<RecentFile>) {
        context.dataStore.edit { preferences ->
            preferences[RECENT_FILES_KEY] = json.encodeToString(list)
        }
    }
}
