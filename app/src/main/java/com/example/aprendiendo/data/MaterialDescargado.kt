package com.example.aprendiendo.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.aprendiendo.remote.Material

// Tabla "descargas" (Room, dentro del teléfono): material guardado para verlo SIN internet
@Entity(tableName = "descargas")
data class MaterialDescargado(
    @PrimaryKey val id: Long,
    val titulo: String,
    val asignatura: String,
    val unidad: String,
    val tipo: String,
    val contenido: String,
    val pregunta: String,
    val alternativas: String,
    val correcta: String
)

// Convierte una descarga en Material, para mostrarla con la misma pantalla
fun MaterialDescargado.comoMaterial() = Material(
    id = id, titulo = titulo, asignatura = asignatura, unidad = unidad, tipo = tipo,
    contenido = contenido, pregunta = pregunta, alternativas = alternativas, correcta = correcta
)
