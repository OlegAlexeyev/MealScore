package de.htw.mealscore.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    fun createApi(
        baseUrl: String,
        okHttpClient: OkHttpClient = defaultOkHttpClient(),
    ): RemoteApi =
        Retrofit.Builder()
            .baseUrl(baseUrl.normalizedBaseUrl())
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RemoteApi::class.java)

    private fun defaultOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            // Nur Basisinformationen loggen, damit keine kompletten JSON-Nutzdaten unnötig in Logs landen.
            level = HttpLoggingInterceptor.Level.BASIC
        }

        return OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    private fun String.normalizedBaseUrl(): String {
        val trimmed = trim()
        require(trimmed.isNotBlank()) { "Server-Adresse darf nicht leer sein." }
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }
}
