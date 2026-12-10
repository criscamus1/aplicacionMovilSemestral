package com.example.aprendiendo.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.aprendiendo.model.asignaturas
import com.example.aprendiendo.model.estudiantes
import com.example.aprendiendo.model.puntajeMatematicas
import com.example.aprendiendo.remote.Sesion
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

    // Solo el material que cargó este docente
    val mios = materialViewModel.materiales.filter { it.autor == Sesion.nombre }

    Pantalla(titulo = "Hola, Prof. ${usuario.nombreSesion.substringBefore(" ")}") {
        Text("1.º Básico A", color = Gris)

        // Resumen de su material
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Contador(mios.count { it.estado == "En revisión" }, "En revisión", AzulClaro, Modifier.weight(1f))
            Contador(mios.count { it.estado == "Publicado" }, "Publicados", VerdeClaro, Modifier.weight(1f))
            Contador(mios.count { it.estado == "Rechazado" || it.estado == "Deshabilitado" }, "Rechazados", RojoClaro, Modifier.weight(1f))
        }

        BotonPrincipal("➕ Cargar material") { navController.navigate("material/nuevo") }

        // Material cargado y su estado (lo autoriza UTP)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Mi material (${mios.size})", Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = { materialViewModel.cargarMateriales(soloPublicados = false) }) { Text("🔄 Actualizar") }
        }
        if (materialViewModel.cargando) CircularProgressIndicator()
        materialViewModel.mensaje?.let { Text(it, color = Rojo) }
        if (mios.isEmpty() && !materialViewModel.cargando) Text("Aún no cargas material.", color = Gris)
        mios.forEach { material ->
            // Rechazado en rojo para que el docente lo note
            val color = if (material.estado == "Rechazado") RojoClaro else FondoGris
            Tarjeta(color) {
                Row {
                    Text(material.titulo, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    EtiquetaEstado(material.estado.orEmpty())
                }
                Text("${material.asignatura} · ${material.unidad} · ${material.tipo}", color = Gris, fontSize = 13.sp)
                material.observacion?.let { if (it.isNotBlank()) Text("UTP: “$it”", color = Gris, fontSize = 13.sp) }
            }
        }

        // Consultas de estudiantes (retroalimentación que piden en sus respuestas malas)
        Text("Consultas de estudiantes (${materialViewModel.consultas.size})", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        if (materialViewModel.consultas.isEmpty()) {
            Text("Sin consultas por ahora.", color = Gris)
        }
        materialViewModel.consultas.forEach { consulta ->
            Tarjeta(AzulClaro) {
                Row {
                    Text("💬 ${consulta.estudiante}", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Text(consulta.fecha, color = Gris, fontSize = 12.sp)
                }
                Text("${consulta.asignatura} · ${consulta.pregunta}", fontSize = 14.sp)
                Text("Respondió: ${consulta.respuesta}", color = Rojo, fontSize = 13.sp)
                Text("“${consulta.comentario}”", color = Gris, fontSize = 14.sp)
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
