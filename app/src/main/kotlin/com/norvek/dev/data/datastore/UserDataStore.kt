package com.norvek.dev.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_data")

class UserDataStore(private val context: Context) {

    companion object {
        private val USER_NAME = stringPreferencesKey("user_name")
        private val USER_BIO = stringPreferencesKey("user_bio")
        private val USER_AVATAR_URI = stringPreferencesKey("user_avatar_uri")
    }

    val userNameFlow: Flow<String> = context.userDataStore.data.map {
        it[USER_NAME] ?: "Zhaleff"
    }

    val userBioFlow: Flow<String> = context.userDataStore.data.map {
        it[USER_BIO] ?: "Developer & Linux Enthusiast"
    }

    val userAvatarUriFlow: Flow<String?> = context.userDataStore.data.map {
        it[USER_AVATAR_URI]
    }

    suspend fun saveProfile(name: String, bio: String) {
        context.userDataStore.edit { prefs ->
            prefs[USER_NAME] = name
            prefs[USER_BIO] = bio
        }
    }

    suspend fun saveAvatar(uri: String) {
        context.userDataStore.edit { prefs ->
            prefs[USER_AVATAR_URI] = uri
        }
    }
}
