package com.example.go_grabapps.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "auth_prefs")

class AuthPreferences(private val context: Context) {

    companion object {
        val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val KEY_REMEMBER_ME = booleanPreferencesKey("remember_me")
        val KEY_SAVED_EMAIL = stringPreferencesKey("saved_email")
    }

    val isLoggedInFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_IS_LOGGED_IN] ?: false
    }

    val rememberMeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_REMEMBER_ME] ?: true
    }

    val savedEmailFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_SAVED_EMAIL] ?: "amira.santi@student.president.ac.id"
    }

    suspend fun saveSession(isLoggedIn: Boolean, rememberMe: Boolean, email: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = isLoggedIn
            prefs[KEY_REMEMBER_ME] = rememberMe
            prefs[KEY_SAVED_EMAIL] = email
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = false
        }
    }
}
