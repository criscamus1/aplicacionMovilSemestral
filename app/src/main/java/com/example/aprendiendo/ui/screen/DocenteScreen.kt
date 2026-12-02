package com.example.aprendiendo.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.aprendiendo.model.asignaturas
import com.example.aprendiendo.model.estudiantes
import com.example.aprendiendo.model.puntajeMatematicas
import com.example.aprendiendo.viewmodel.MaterialViewModel
import com.example.aprendiendo.viewmodel.UsuarioViewModel

// ======================= 1. DOCENTE · INICIO =======================
@Composable
fun DocenteScreen(
    navController: NavController,
    usuarioViewModel: UsuarioViewModel,
    materialViewModel: MaterialViewModel
) {
    val usuario by usuarioViewModel.estado.collectAsState()

    // Al entrar, trae del backend todo el material (para ver en qué estado está el suyo)
    LaunchedEffect(Unit) { materialViewModel.cargarMateriales(soloPublicados = false) }

    Pantalla(titulo = "Hola, Prof. ${usuario.nombreSesion.substringBefore(" ")}") {
        Text("1.º Básico A", color = Gris)

        BotonPrincipal("➕ Cargar material") { navController.navigate("material/nuevo") }

        // Material cargado y su estado (lo autoriza UTP)
        Text("Material", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        if (materialViewModel.cargando) CircularProgressIndicator()
        materialViewModel.mensaje?.let { Text(it, color = Rojo) }
        materialViewModel.materiales.forEach { material ->
            Tarjeta {
                Row {
                    Text(material.titulo, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    EtiquetaEstado(material.estado.orEmpty())
                }
                Text("${material.asignatura} · ${material.unidad} · ${material.tipo}", color = Gris, fontSize = 13.sp)
                material.observacion?.let { if (it.isNotBlank()) Text("UTP: “$it”", color = Gris, fontSize = 13.sp) }
            }
        }

        // Puntajes: al tocar un estudiante se abre su informe
        Text("Puntajes · Matemáticas", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Toca un estudiante para ver su informe", color = Gris, fontSize = 13.sp)
        estudiantes.forEachIndexed { i, estudiante ->
            Tarjeta(onClick = { navController.navigate("informe/$i") }) {
                Row {
                    Text(estudiante.nombre, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    val respuestas = estudiante.respuestas
                    Text(if (respuestas == null) "Pendiente ›" else "${puntajeMatematicas(respuestas)}/3 ›")
                }
            }
        }
    }
}

// informe del docente
@Composable
fun InformeScreen(navController: NavController, indice: Int) {
    val context = LocalContext.current
    val aviso = { Toast.makeText(context, "Para una futura actualización", Toast.LENGTH_SHORT).show() }

    val estudiante = estudiantes[indice]
    val respuestas = estudiante.respuestas
    val preguntas = asignaturas[0].preguntas
    var observacion by remember { mutableStateOf("") }

    Pantalla(titulo = "Informe · ${estudiante.nombre}", onVolver = { navController.popBackStack() }) {
        if (respuestas == null) {
            Text("Este estudiante aún no rinde la prueba.", fontSize = 18.sp)
        } else {
            Text("Matemáticas · Unidad 2 · ${puntajeMatematicas(respuestas)}/3", color = Gris)

            // Regla simple
            Tarjeta(VerdeClaro) {
                Text("Fortalezas", color = Verde, fontWeight = FontWeight.Bold)
                preguntas.forEachIndexed { n, pregunta ->
                    if (respuestas[n] == pregunta.correcta) Text("• ${pregunta.texto}")
                }
            }
            Tarjeta(RojoClaro) {
                Text("Necesita refuerzo", color = Rojo, fontWeight = FontWeight.Bold)
                preguntas.forEachIndexed { n, pregunta ->
                    if (respuestas[n] != pregunta.correcta) Text("• ${pregunta.texto} (respondió ${respuestas[n]})")
                }
            }

            CampoTexto(observacion, { observacion = it }, "Observación del docente", null)
            Text("🔒 El estudiante no ve este informe", fontSize = 13.sp, color = Gris)
            BotonPrincipal("Validar informe", onClick = aviso)
        }
    }
}
