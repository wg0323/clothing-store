package com.clothingstore.app.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface AuthApi {

    @POST("api/app/auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResult<TokenResponse>

    @POST("api/app/auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): ApiResult<TokenResponse>

    @POST("api/app/auth/logout")
    suspend fun logout(@Body body: RefreshRequest): ApiResult<Unit>

    @GET("api/auth/me")
    suspend fun me(): ApiResult<UserDto>

    @POST("api/app/qr/{ticket}/scan")
    suspend fun scan(@Path("ticket") ticket: String, @Body body: QrScanRequest): ApiResult<QrScanResponse>

    @POST("api/app/qr/{ticket}/confirm")
    suspend fun confirm(@Path("ticket") ticket: String): ApiResult<Unit>

    @POST("api/app/qr/{ticket}/cancel")
    suspend fun cancel(@Path("ticket") ticket: String): ApiResult<Unit>
}

class ApiException(val code: Int, override val message: String) : RuntimeException(message)

suspend fun <T : Any> unwrap(block: suspend () -> ApiResult<T>): T {
    val result = block()
    val data = result.data
    if (result.code != 0 || data == null) {
        throw ApiException(result.code, result.message)
    }
    return data
}

suspend fun unwrapUnit(block: suspend () -> ApiResult<Unit>) {
    val result = block()
    if (result.code != 0) {
        throw ApiException(result.code, result.message)
    }
}
