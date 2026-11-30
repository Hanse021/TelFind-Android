package com.hanse021.telfind.data

import android.content.Context
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private const val PREFS = "telfind_preferences"
    private const val KEY_BASE_URL = "api_base_url"
    private const val KEY_TOKEN = "auth_token"
    private var currentBaseUrl: String? = null
    private var api: TelFindApi? = null

    fun baseUrl(context: Context): String = prefs(context).getString(KEY_BASE_URL, "http://127.0.0.1:4000/")!!

    fun setBaseUrl(context: Context, value: String) {
        val normalized = value.trim().let { if (it.endsWith("/")) it else "$it/" }
        require(normalized.startsWith("http://") || normalized.startsWith("https://")) { "Alamat server harus diawali http:// atau https://" }
        prefs(context).edit().putString(KEY_BASE_URL, normalized).apply()
        synchronized(this) {
            api = null
            currentBaseUrl = null
        }
    }

    fun service(context: Context): TelFindApi {
        val base = baseUrl(context)
        synchronized(this) {
            if (api == null || currentBaseUrl != base) {
                val tokenInterceptor = Interceptor { chain ->
                    val token = prefs(context).getString(KEY_TOKEN, null)
                    val request = chain.request().newBuilder().apply {
                        if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                    }.build()
                    chain.proceed(request)
                }
                val client = OkHttpClient.Builder()
                    .addInterceptor(tokenInterceptor)
                    .connectTimeout(20, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build()
                api = Retrofit.Builder()
                    .baseUrl(base)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(TelFindApi::class.java)
                currentBaseUrl = base
            }
            return api!!
        }
    }

    fun saveToken(context: Context, token: String) = prefs(context).edit().putString(KEY_TOKEN, token).apply()
    fun token(context: Context): String? = prefs(context).getString(KEY_TOKEN, null)
    fun clearSession(context: Context) = prefs(context).edit().remove(KEY_TOKEN).apply()
    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
