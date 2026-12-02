package com.example.aprendiendo.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Los endpoints del backend
interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/auth/register")
    suspend fun registrar(@Body request: RegistroRequest): Response<String>

    // Docente y UTP: todo el material
    @GET("api/materiales")
    suspend fun getMateriales(@Header("Authorization") token: String): Response<List<Material>>

    // Estudiante: solo lo publicado
    @GET("api/materiales/publicados")
    suspend fun getPublicados(@Header("Authorization") token: String): Response<List<Material>>

    // Docente y UTP: cargar material
    @POST("api/materiales")
    suspend fun crearMaterial(
        @Header("Authorization") token: String,
        @Body material: Material
    ): Response<Material>

    // UTP: autorizar, rechazar o deshabilitar
    @PUT("api/materiales/{id}/estado")
    suspend fun cambiarEstado(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: EstadoRequest
    ): Response<Material>
}
