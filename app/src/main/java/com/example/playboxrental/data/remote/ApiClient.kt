package com.example.playboxrental.data.remote

import android.content.Context
import com.example.playboxrental.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    /**
     * Gunakan:
     * - http://127.0.0.1:3000/api/  -> HP fisik via USB (jalankan: adb reverse tcp:3000 tcp:3000)
     * - http://192.168.1.24:3000/api/ -> HP fisik via Wi-Fi yang sama (sesuaikan IP laptop)
     * - http://10.0.2.2:3000/api/   -> Android Emulator
     */
    const val BASE_URL = "http://127.0.0.1:3000/api/"

    @Volatile
    private var sessionManager: SessionManager? = null

    @Volatile
    private var apiService: ApiService? = null

    fun init(context: Context) {
        if (sessionManager == null) {
            sessionManager = SessionManager(context.applicationContext)
        }
    }

    fun getSessionManager(context: Context): SessionManager {
        init(context)
        return sessionManager!!
    }

    fun getService(context: Context): ApiService {
        init(context)
        return apiService ?: synchronized(this) {
            apiService ?: buildRetrofit().create(ApiService::class.java).also {
                apiService = it
            }
        }
    }

    private fun buildRetrofit(): Retrofit {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authInterceptor = Interceptor { chain ->
            val token = sessionManager?.getToken()
            val requestBuilder = chain.request().newBuilder()
                .addHeader("Accept", "application/json")

            if (!token.isNullOrBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }

            chain.proceed(requestBuilder.build())
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
