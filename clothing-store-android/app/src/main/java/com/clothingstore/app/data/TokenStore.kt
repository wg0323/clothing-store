package com.clothingstore.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import java.util.UUID

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth")

data class Tokens(val access: String?, val refresh: String?)

class TokenStore(private val context: Context) {

    private val accessKey = stringPreferencesKey("access_token")
    private val refreshKey = stringPreferencesKey("refresh_token")
    private val deviceKey = stringPreferencesKey("device_id")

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

    /**
     * 设备标识，首次启动生成后不再变化；登出只清令牌，清掉它会被 starter 判成换设备。
     */
    suspend fun readDeviceId(): String {
        val existing = context.authDataStore.data.first()[deviceKey]
        if (!existing.isNullOrBlank()) {
            return existing
        }
        val created = UUID.randomUUID().toString()
        context.authDataStore.edit { preferences -> preferences[deviceKey] = created }
        return created
    }

    suspend fun clear() {
        context.authDataStore.edit { preferences ->
            preferences.remove(accessKey)
            preferences.remove(refreshKey)
        }
    }
}
