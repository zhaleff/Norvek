package com.norvek.dev.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.norvek.dev.domain.model.Annotation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

private val Context.annotationsDataStore: DataStore<Preferences>
    by preferencesDataStore(name = "norvek_annotations")

class AnnotationDataStore(private val context: Context) {

    private val ANNOTATIONS_KEY = stringPreferencesKey("annotations_list")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val allFlow: Flow<List<Annotation>> = context.annotationsDataStore.data.map { prefs ->
        val raw = prefs[ANNOTATIONS_KEY] ?: return@map emptyList()
        runCatching { json.decodeFromString<List<Annotation>>(raw) }.getOrElse { emptyList() }
    }

    fun getRecentAnnotations(limit: Int = 2): Flow<List<Annotation>> =
        allFlow.map { list ->
            list.sortedByDescending { it.timestamp }.take(limit)
        }

    fun getAnnotationsForFile(fileUri: String): Flow<List<Annotation>> =
        allFlow.map { list ->
            list.filter { it.fileUri == fileUri }.sortedByDescending { it.timestamp }
        }

    suspend fun addAnnotation(
        fileUri: String,
        fileName: String,
        quote: String,
        page: Int,
        colorHex: String = "PRIMARY"
    ) {
        val current = allFlow.first()
        val new = Annotation(
            id = UUID.randomUUID().toString(),
            fileUri = fileUri,
            fileName = fileName,
            quote = quote,
            page = page,
            colorHex = colorHex,
            timestamp = System.currentTimeMillis()
        )
        save((listOf(new) + current).take(100))
    }

    suspend fun deleteAnnotation(id: String) {
        save(allFlow.first().filterNot { it.id == id })
    }

    private suspend fun save(list: List<Annotation>) {
        context.annotationsDataStore.edit {
            it[ANNOTATIONS_KEY] = json.encodeToString(list)
        }
    }
}
