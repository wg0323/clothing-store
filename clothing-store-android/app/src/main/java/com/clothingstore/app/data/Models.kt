package com.clothingstore.app.data

data class ApiResult<T>(
    val code: Int,
    val message: String,
    val data: T?
)

data class LoginRequest(
    val grantType: String = "password",
    val username: String,
    val password: String,
    val deviceId: String
)

data class RefreshRequest(
    val refreshToken: String,
    val deviceId: String
)

data class TokenResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long
)

data class UserDto(
    val id: String,
    val username: String,
    val nickname: String,
    val avatarUrl: String?
)

data class QrScanRequest(
    val device: String
)

data class QrScanResponse(
    val webAgent: String,
    val webIp: String,
    val expiresIn: Long
)
