package com.clothingstore.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepository(
    private val api: AuthApi,
    private val tokenManager: TokenManager
) {

    private val _session = MutableStateFlow<UserDto?>(null)
    val session: StateFlow<UserDto?> = _session.asStateFlow()

    suspend fun restore() {
        tokenManager.load()
        if (tokenManager.accessToken == null) {
            return
        }
        runCatching { unwrap { api.me() } }
            .onSuccess { _session.value = it }
            .onFailure { tokenManager.clear() }
    }

    suspend fun login(username: String, password: String) {
        val token = unwrap {
            api.login(LoginRequest(username = username.trim(), password = password,
                deviceId = tokenManager.requireDeviceId()))
        }
        tokenManager.save(token)
        try {
            _session.value = unwrap { api.me() }
        } catch (exception: Exception) {
            tokenManager.clear()
            throw exception
        }
    }

    suspend fun logout() {
        val refresh = tokenManager.refreshToken
        if (refresh != null) {
            runCatching { api.logout(RefreshRequest(refresh, tokenManager.requireDeviceId())) }
        }
        tokenManager.clear()
        _session.value = null
    }
}
