package com.norvek.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "favorites")

object FavoritesStore {
    private val FAVORITES_KEY = stringPreferencesKey("favorite_uris")

    fun favoriteUris(context: Context): Flow<Set<String>> =
        context.dataStore.data.map { prefs ->
            prefs[FAVORITES_KEY]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toSet()
                ?: emptySet()
        }

    suspend fun toggle(context: Context, uri: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[FAVORITES_KEY]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toMutableSet()
                ?: mutableSetOf()
            if (uri in current) current.remove(uri) else current.add(uri)
            prefs[FAVORITES_KEY] = current.joinToString(",")
        }
    }
}
