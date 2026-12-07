package com.example.pamucp2.data

import android.content.Context
import com.example.pamucp2.apiservice.AuthInterceptor
import com.example.pamucp2.apiservice.TernakApiService
import com.example.pamucp2.repositori.AuthRepository
import com.example.pamucp2.repositori.TernakRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

interface AppContainer {
    val tokenManager: TokenManager
    val authRepository: AuthRepository
    val ternakRepository: TernakRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    // 10.0.2.2 mengarah ke localhost komputer dari Emulator Android
    private val baseUrl = "http://10.0.2.2:3000/api/v1/"

    override val tokenManager: TokenManager by lazy {
        TokenManager(context.applicationContext)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val apiService: TernakApiService by lazy {
        retrofit.create(TernakApiService::class.java)
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepository(apiService, tokenManager)
    }

    override val ternakRepository: TernakRepository by lazy {
        TernakRepository(apiService, tokenManager)
    }
}