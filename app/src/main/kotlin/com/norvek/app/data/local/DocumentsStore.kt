package com.norvek.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.norvek.app.ui.screens.Document
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "documents")

object DocumentsStore {
    private val DOCUMENTS_KEY = stringPreferencesKey("all_documents")
    private val json = Json { ignoreUnknownKeys = true }

    fun allDocuments(context: Context): Flow<List<Document>> =
        context.dataStore.data.map { prefs ->
            prefs[DOCUMENTS_KEY]
                ?.takeIf { it.isNotBlank() }
                ?.let { json.decodeFromString<List<Document>>(it) }
                ?: emptyList()
        }

    suspend fun save(context: Context, documents: List<Document>) {
        context.dataStore.edit { prefs ->
            prefs[DOCUMENTS_KEY] = json.encodeToString(documents)
        }
    }

    suspend fun addOrUpdate(context: Context, document: Document) {
        context.dataStore.edit { prefs ->
            val current = prefs[DOCUMENTS_KEY]
                ?.takeIf { it.isNotBlank() }
                ?.let { json.decodeFromString<MutableList<Document>>(it) }
                ?.toMutableList()
                ?: mutableListOf()
            val index = current.indexOfFirst { it.id == document.id }
            if (index >= 0) {
                current[index] = document
            } else {
                current.add(0, document)
            }
            prefs[DOCUMENTS_KEY] = json.encodeToString(current)
        }
    }

    suspend fun remove(context: Context, documentId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[DOCUMENTS_KEY]
                ?.takeIf { it.isNotBlank() }
                ?.let { json.decodeFromString<MutableList<Document>>(it) }
                ?.toMutableList()
                ?: mutableListOf()
            current.removeAll { it.id == documentId }
            prefs[DOCUMENTS_KEY] = json.encodeToString(current)
        }
    }
}
