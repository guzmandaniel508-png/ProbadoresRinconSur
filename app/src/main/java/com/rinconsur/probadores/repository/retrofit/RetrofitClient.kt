package com.rinconsur.probadores.repository.retrofit

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Crea la instancia de Retrofit (patrón singleton con `object`).
 *
 * BASE_URL:
 *  - Emulador de Android Studio: http://10.0.2.2:8080/  (10.0.2.2 = el PC donde corre Spring Boot)
 *  - Celular físico: http://IP_DEL_PC:8080/  (ej: http://192.168.1.15:8080/), mismo Wi-Fi que el PC
 */
object RetrofitClient {

    const val BASE_URL = "http://10.0.2.2:8080/"

    /** Fábrica con URL configurable: los tests la usan para apuntar a un servidor falso (MockWebServer). */
    fun crearApi(baseUrl: String = BASE_URL): RegistroUsoApiService {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        val cliente = OkHttpClient.Builder()
            .addInterceptor(logging) // muestra request/response en Logcat
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create()) // JSON <-> data class
            .build()
            .create(RegistroUsoApiService::class.java)
    }

    /** Instancia usada por la app (se crea una sola vez, al primer uso). */
    val instance: RegistroUsoApiService by lazy { crearApi() }
}