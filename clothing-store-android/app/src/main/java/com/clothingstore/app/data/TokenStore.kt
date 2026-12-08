package com.clothingstore.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth")

data class Tokens(val access: String?, val refresh: String?)

class TokenStore(private val context: Context) {

    private val accessKey = stringPreferencesKey("access_token")
    private val refreshKey = stringPreferencesKey("refresh_token")

    suspend fun read(): Tokens {
        val preferences = context.authDataStore.data.first()
        return Tokens(preferences[accessKey], preferences[refreshKey])
    }

    suspend fun write(access: String, refresh: String) {
        context.authDataStore.edit { preferences ->
            preferences[accessKey] = access
            preferences[refreshKey] = refresh
        }
    }

    suspend fun clear() {
        context.authDataStore.edit { preferences -> preferences.clear() }
    }
}
