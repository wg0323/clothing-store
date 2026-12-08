package com.clothingstore.app.data

import android.content.Context
import com.clothingstore.app.BuildConfig
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {

    private val gson = GsonBuilder().create()

    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
    }

    private val baseClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val baseRetrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(baseClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    private val refreshApi = baseRetrofit.create(AuthApi::class.java)

    val tokenManager = TokenManager(TokenStore(context.applicationContext))

    private val authClient = baseClient.newBuilder()
        .addInterceptor(AuthInterceptor(tokenManager))
        .authenticator(TokenAuthenticator(tokenManager, refreshApi))
        .build()

    private val api = baseRetrofit.newBuilder()
        .client(authClient)
        .build()
        .create(AuthApi::class.java)

    val authRepository = AuthRepository(api, tokenManager)
    val qrRepository = QrRepository(api)
}
