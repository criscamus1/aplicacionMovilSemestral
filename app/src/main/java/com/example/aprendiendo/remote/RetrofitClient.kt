package com.example.aprendiendo.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory

// Cliente HTTP (igual que la guía de Retrofit)
object RetrofitClient {
    // 10.0.2.2 = "el computador" visto desde el emulador.
    // Con un celular real, cambia por la IP de tu PC (ej: "http://192.168.1.15:8080/")
    private const val BASE_URL = "http://10.0.2.2:8080/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(ScalarsConverterFactory.create()) // textos simples
            .addConverterFactory(GsonConverterFactory.create())    // JSON
            .build()
            .create(ApiService::class.java)
    }
}

// Datos de la sesión actual
object Sesion {
    var token = ""
    var nombre = ""
    var perfil = ""

    fun cerrar() {
        token = ""
        nombre = ""
        perfil = ""
    }
}
