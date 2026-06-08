package com.example.clinica_veterinaria.data.pref

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class TokenManager(private val context: Context) {

    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val USERNAME_KEY = stringPreferencesKey("username")
        private val IS_STAFF_KEY = stringPreferencesKey("is_staff")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
    }

    val accessToken: Flow<String?> = context.dataStore.data.map { it[ACCESS_TOKEN_KEY] }
    val refreshToken: Flow<String?> = context.dataStore.data.map { it[REFRESH_TOKEN_KEY] }
    val username: Flow<String?> = context.dataStore.data.map { it[USERNAME_KEY] }
    val isStaff: Flow<Boolean> = context.dataStore.data.map { it[IS_STAFF_KEY]?.toBoolean() ?: false }
    val userId: Flow<Int?> = context.dataStore.data.map { it[USER_ID_KEY]?.toIntOrNull() }

    suspend fun getAccessToken(): String? = context.dataStore.data.first()[ACCESS_TOKEN_KEY]

    suspend fun saveTokens(
        accessToken: String,
        refreshToken: String,
        username: String,
        isStaff: Boolean,
        userId: Int
    ) {
        context.dataStore.edit {
            it[ACCESS_TOKEN_KEY] = accessToken
            it[REFRESH_TOKEN_KEY] = refreshToken
            it[USERNAME_KEY] = username
            it[IS_STAFF_KEY] = isStaff.toString()
            it[USER_ID_KEY] = userId.toString()
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}
