package com.example.aprendiendo.remote

// ---- Login y registro ----
data class LoginRequest(
    val correo: String,
    val clave: String
)

data class LoginResponse(
    val token: String,     // token JWT
    val nombre: String,
    val perfil: String     // "Estudiante", "Docente" o "UTP"
)

data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val clave: String,
    val perfil: String
)

// material
data class Material(
    val id: Long? = null,
    val titulo: String,
    val asignatura: String,
    val unidad: String,
    val tipo: String,                  // "Guía" o "Actividad"
    val contenido: String,
    val pregunta: String? = "",        // solo si es actividad
    val alternativas: String? = "",    // separadas por coma: "9,8,10"
    val correcta: String? = "",
    val autor: String? = null,
    val estado: String? = null,        // "En revisión", "Publicado", "Rechazado" o "Deshabilitado"
    val observacion: String? = null
)

// ---- UTP autoriza o rechaza ----
data class EstadoRequest(
    val estado: String,
    val observacion: String
)
