package com.example.aprendiendo.ui.screen

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.aprendiendo.remote.Material
import com.example.aprendiendo.remote.Sesion
import com.example.aprendiendo.viewmodel.MaterialViewModel

// DOCENTE y UTP: cargar material (se guarda en MySQL a través del backend)
@Composable
fun MaterialFormScreen(navController: NavController, viewModel: MaterialViewModel) {
    val context = LocalContext.current

    var asignatura by remember { mutableStateOf("Matemáticas") }
    var unidad by remember { mutableStateOf("Unidad 1") }
    var abierto by remember { mutableStateOf(false) }   // ¿lista de unidades abierta?
    var tipo by remember { mutableStateOf("Guía") }
    var titulo by remember { mutableStateOf("") }
    var contenido by remember { mutableStateOf("") }
    var pregunta by remember { mutableStateOf("") }
    var alternativas by remember { mutableStateOf("") }
    var correcta by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    // Unidades de la asignatura elegida (si UTP crea una nueva, aparece aquí)
    val unidadesAsignatura = viewModel.unidades.filter { it.asignatura == asignatura }.sortedBy { it.numero }

    Pantalla(titulo = "Cargar material", onVolver = { navController.popBackStack() }) {
        // Asignatura
        Text("Asignatura", fontWeight = FontWeight.Bold)
        listOf("Matemáticas", "Lenguaje", "Ciencias", "Historia y Geografía").chunked(2).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                fila.forEach { nombre ->
                    Opcion(nombre, asignatura == nombre, Modifier.weight(1f)) { asignatura = nombre }
                }
            }
        }

        // Escoger unidad
        Box {
            OutlinedTextField(
                value = unidad,
                onValueChange = {},
                readOnly = true,
                label = { Text("Escoger unidad") },
                trailingIcon = { Icon(Icons.Filled.ArrowDropDown, null) },
                modifier = Modifier.fillMaxWidth()
            )

            Box(Modifier.matchParentSize().clickable { abierto = true })
            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                if (unidadesAsignatura.isEmpty()) {
                    listOf("Unidad 1", "Unidad 2", "Unidad 3").forEach { opcion ->
                        DropdownMenuItem(text = { Text(opcion) }, onClick = { unidad = opcion; abierto = false })
                    }
                } else {
                    unidadesAsignatura.forEach { u ->
                        DropdownMenuItem(
                            text = { Text("Unidad ${u.numero} · ${u.nombre}") },
                            onClick = { unidad = "Unidad ${u.numero}"; abierto = false }
                        )
                    }
                }
            }
        }
        // Tipo de material
        Text("Tipo", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Guía", "Actividad").forEach { opcion ->
                Opcion(opcion, tipo == opcion, Modifier.weight(1f)) { tipo = opcion }
            }
        }

        CampoTexto(titulo, { titulo = it }, "Título", null)
        CampoTexto(contenido, { contenido = it }, "Contenido o explicación", null)

        // La pregunta solo se pide si es actividad
        if (tipo == "Actividad") {
            CampoTexto(pregunta, { pregunta = it }, "Pregunta", null)
            CampoTexto(alternativas, { alternativas = it }, "Alternativas (separadas por coma)", null)
            CampoTexto(correcta, { correcta = it }, "Respuesta correcta", null)
        }

        Text(
            if (Sesion.perfil == "UTP") "Lo que carga UTP queda publicado de inmediato."
            else "UTP debe autorizar el material antes de que lo vean los estudiantes.",
            fontSize = 13.sp, color = Gris
        )

        error?.let { Text(it, color = Rojo) }
        viewModel.mensaje?.let { Text(it, color = Rojo) }

        BotonPrincipal(if (viewModel.cargando) "Guardando..." else "Guardar material", habilitado = !viewModel.cargando) {
            if (titulo.isBlank() || contenido.isBlank()) {
                error = "Completa el título y el contenido"
            } else {
                error = null
                val nuevo = Material(
                    titulo = titulo.trim(),
                    asignatura = asignatura,
                    unidad = unidad,
                    tipo = tipo,
                    contenido = contenido.trim(),
                    pregunta = pregunta.trim(),
                    alternativas = alternativas.trim(),
                    correcta = correcta.trim()
                )
                viewModel.crearMaterial(nuevo) {
                    Toast.makeText(context, "Material guardado", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }
            }
        }
    }
}
