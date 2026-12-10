package com.example.aprendiendo.model

import androidx.compose.ui.graphics.Color

// Una pregunta de la prueba
data class Pregunta(
    val texto: String,
    val opciones: List<String>,
    val correcta: String
)

data class Asignatura(
    val nombre: String,
    val emoji: String,
    val color: Color,
    val oa: String,
    val objetivos: List<String>,
    val explicacion: String,
    val ejemplo: String,
    val preguntas: List<Pregunta>,
    val estadoUtp: String
)

// solo son ejemplos

val asignaturas = listOf(
    Asignatura(
        "Matemáticas", "🔢", Color(0xFFDDE7FD), "OA 7 · Sumar y restar hasta 20",
        listOf("✅ OA 1 · Contar del 0 al 100", "▶️ OA 7 · Sumar y restar hasta 20", "⏳ OA 2 · Números ordinales"),
        "Sumar es juntar. Tienes 3 manzanas y te regalan 2. ¡Ahora tienes 5!", "3 + 2 = 5",
        listOf(
            Pregunta("¿Cuánto es 3 + 6?", listOf("9", "8", "10"), "9"),
            Pregunta("Si tienes 7 lápices y pierdes 2, ¿cuántos te quedan?", listOf("5", "9", "4"), "5"),
            Pregunta("¿Cuánto es 12 − 3?", listOf("9", "8", "15"), "9")
        ),
        "Publicado"
    ),
    Asignatura(
        "Lenguaje", "📖", Color(0xFFFFE9D6), "Escritura de palabras",
        listOf("▶️ Escritura de palabras"),
        "La H no suena, pero se escribe: helado, hola. Los nombres de personas empiezan con mayúscula: Sofía.", "helado · Sofía",
        listOf(
            Pregunta("¿\"Helado\" se escribe con H?", listOf("Sí", "No"), "Sí"),
            Pregunta("¿El nombre de una persona empieza con mayúscula?", listOf("Sí", "No"), "Sí"),
            Pregunta("¿La \"ola\" del mar lleva H?", listOf("Sí", "No"), "No")
        ),
        "En revisión"
    ),
    Asignatura(
        "Ciencias", "🌱", Color(0xFFDCF2E3), "OA 2, 3 y 7 · Animales, plantas y hábitos",
        listOf("✅ OA 2 · Animales", "▶️ OA 3 · Partes de las plantas", "⏳ OA 7 · Hábitos saludables"),
        "Las plantas tienen raíz, tallo, hojas y flores. La raíz está bajo la tierra.", "raíz · tallo · hoja",
        listOf(
            Pregunta("¿Qué parte de la planta está bajo la tierra?", listOf("Raíz", "Flor", "Hoja"), "Raíz"),
            Pregunta("¿Qué animal tiene plumas?", listOf("Gallina", "Perro", "Pez"), "Gallina"),
            Pregunta("¿Cuál es un hábito saludable?", listOf("Lavarse las manos", "Comer muchos dulces", "Dormir muy poco"), "Lavarse las manos")
        ),
        "En revisión"
    ),
    Asignatura(
        "Historia y Geografía", "🌎", Color(0xFFF1E2F8), "OA 1 y 5 · Calendario y símbolos de Chile",
        listOf("▶️ OA 1 · Días y meses", "⏳ OA 5 · Símbolos de Chile"),
        "La semana tiene 7 días y el año tiene 12 meses. La bandera de Chile es blanca, azul y roja.", "7 días · 12 meses",
        listOf(
            Pregunta("¿Qué día viene después del lunes?", listOf("Martes", "Domingo", "Jueves"), "Martes"),
            Pregunta("¿Cuántos meses tiene un año?", listOf("12", "7", "10"), "12"),
            Pregunta("¿Cuál es la bandera de Chile?", listOf("🇦🇷", "🇨🇱", "🇵🇪"), "🇨🇱")
        ),
        "Autorizado"
    )
)

// docente vera el informe
data class Estudiante(
    val nombre: String,
    val respuestas: List<String>?
)

val estudiantes = listOf(
    Estudiante("Sofía P.", listOf("9", "5", "9")),
    Estudiante("Tomás R.", listOf("9", "5", "8")),
    Estudiante("Valentina M.", listOf("9", "5", "9")),
    Estudiante("Benjamín S.", null)
)

// Cuenta cuántas respuestas de Matemáticas están buenas
fun puntajeMatematicas(respuestas: List<String>): Int {
    val preguntas = asignaturas[0].preguntas
    return preguntas.indices.count { respuestas.getOrNull(it) == preguntas[it].correcta }
}

// ---------------- UNIDADES ----------------
// UTP puede agregar más (se guardan en MaterialViewModel)
data class Unidad(
    val asignatura: String,   // "Matemáticas", "Lenguaje"...
    val numero: Int,          // 1, 2, 3...
    val nombre: String,       // objetivo de aprendizaje
    val estado: String = "Habilitada"
)

val unidadesIniciales = listOf(
    Unidad("Matemáticas", 1, "OA 1 · Contar del 0 al 100"),
    Unidad("Matemáticas", 2, "OA 7 · Sumar y restar hasta 20"),
    Unidad("Matemáticas", 3, "OA 2 · Números ordinales"),
    Unidad("Lenguaje", 1, "Escritura de palabras"),
    Unidad("Lenguaje", 2, "Palabras con H"),
    Unidad("Lenguaje", 3, "Uso de mayúsculas"),
    Unidad("Ciencias", 1, "OA 2 · Animales"),
    Unidad("Ciencias", 2, "OA 3 · Partes de las plantas"),
    Unidad("Ciencias", 3, "OA 7 · Hábitos saludables"),
    Unidad("Historia y Geografía", 1, "OA 1 · Días de la semana"),
    Unidad("Historia y Geografía", 2, "OA 1 · Meses del año"),
    Unidad("Historia y Geografía", 3, "OA 5 · Símbolos de Chile")
)

// ---------------- HISTORIAL (lo ve UTP) ----------------
// Cada carga, autorización, rechazo o unidad nueva agrega un Cambio (ver MaterialViewModel)
data class Cambio(
    val fecha: String,
    val accion: String,       // "Cargado", "Publicado", "Rechazado", "Deshabilitado", "Unidad creada"
    val que: String,
    val quien: String,
    val observacion: String = ""
)

// ---------------- CONSULTAS (estudiante -> docente) ----------------
// Cuando el estudiante tiene una respuesta mala, puede pedir retroalimentación al profesor
data class Consulta(
    val fecha: String,
    val estudiante: String,
    val asignatura: String,
    val pregunta: String,
    val respuesta: String,    // lo que respondió el estudiante
    val comentario: String    // su duda
)

val historialInicial = listOf(
    Cambio("28-10-2026 10:15", "Publicado", "Sumar es juntar", "Jefatura UTP"),
    Cambio("27-10-2026 09:40", "Publicado", "Palabras con H", "Jefatura UTP"),
    Cambio("25-10-2026 16:05", "Cargado", "Partes de la planta", "Andrea Rojas")
)
