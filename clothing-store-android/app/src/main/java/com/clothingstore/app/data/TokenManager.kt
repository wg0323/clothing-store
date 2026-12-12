package com.clothingstore.app.data

class TokenManager(private val store: TokenStore) {

    @Volatile
    var accessToken: String? = null
        private set

    @Volatile
    var refreshToken: String? = null
        private set

    @Volatile
    var deviceId: String? = null
        private set

    suspend fun load() {
        val tokens = store.read()
        accessToken = tokens.access
        refreshToken = tokens.refresh
        deviceId = store.readDeviceId()
    }

    suspend fun requireDeviceId(): String {
        deviceId?.let { return it }
        return store.readDeviceId().also { deviceId = it }
    }

    suspend fun save(token: TokenResponse) {
        accessToken = token.accessToken
        refreshToken = token.refreshToken
        store.write(token.accessToken, token.refreshToken)
    }

    suspend fun clear() {
        accessToken = null
        refreshToken = null
        store.clear()
    }
}
