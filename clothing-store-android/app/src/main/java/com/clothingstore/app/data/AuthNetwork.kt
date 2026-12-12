package com.clothingstore.app.data

import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenManager.accessToken ?: return chain.proceed(chain.request())
        val request = chain.request().newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(request)
    }
}

/**
 * 401 时用 refresh token 换新令牌并重放一次，多个并发请求共用同一把锁，只有第一个真正刷新。
 */
class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApi: AuthApi
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val authorization = response.request.header("Authorization") ?: return null
        synchronized(lock) {
            val current = tokenManager.accessToken
            val used = authorization.removePrefix("Bearer ")
            if (current != null && current != used) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $current")
                    .build()
            }
            val refresh = tokenManager.refreshToken ?: return null
            val result = runBlocking {
                runCatching {
                    refreshApi.refresh(RefreshRequest(refresh, tokenManager.requireDeviceId()))
                }.getOrNull()
            }
            val data = result?.data
            if (result == null || result.code != 0 || data == null) {
                runBlocking { tokenManager.clear() }
                return null
            }
            runBlocking { tokenManager.save(data) }
            return response.request.newBuilder()
                .header("Authorization", "Bearer ${data.accessToken}")
                .build()
        }
    }
}
