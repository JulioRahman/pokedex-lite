package com.juliorahman.pokedex.core.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "session_preferences",
)

class SessionManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val dataStore = context.sessionDataStore

    suspend fun saveSession(email: String) {
        dataStore.edit { preferences ->
            preferences[USER_EMAIL_KEY] = email
        }
    }

    fun getSession(): Flow<String?> =
        dataStore.data.map { preferences ->
            preferences[USER_EMAIL_KEY]
        }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    companion object {
        val USER_EMAIL_KEY = stringPreferencesKey("user_email")
    }
}
