package com.example.aprendiendo.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.aprendiendo.model.asignaturas
import com.example.aprendiendo.remote.Material
import com.example.aprendiendo.remote.Sesion
import com.example.aprendiendo.viewmodel.MaterialViewModel
import com.example.aprendiendo.viewmodel.PruebaViewModel
import com.example.aprendiendo.viewmodel.UsuarioViewModel

@Composable
fun InicioScreen(
    navController: NavController,
    usuarioViewModel: UsuarioViewModel,
    pruebaViewModel: PruebaViewModel
) {
    val usuario by usuarioViewModel.estado.collectAsState()
    val prueba by pruebaViewModel.estado.collectAsState()

    // Avance = pruebas rendidas / total de asignaturas
    val rendidas = prueba.puntajes.size
    val avance = rendidas / asignaturas.size.toFloat()

    Pantalla(titulo = "¡Hola, ${usuario.nombreSesion.substringBefore(" ")}!") {

        // BARRA DE AVANCE
        Tarjeta(AzulClaro) {
            Text("Mi avance: $rendidas de ${asignaturas.size} pruebas", fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { avance }, modifier = Modifier.fillMaxWidth().height(10.dp))
            Text("${(avance * 100).toInt()}%", color = Gris)
        }

        // Material del backend y descargas sin internet
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { navController.navigate("materiales") }, modifier = Modifier.weight(1f)) {
                Text("📚 Material")
            }
            OutlinedButton(onClick = { navController.navigate("descargas") }, modifier = Modifier.weight(1f)) {
                Text("📥 Mis descargas")
            }
        }

        Text("Elige una asignatura", color = Gris, fontSize = 18.sp)
        asignaturas.forEachIndexed { i, asignatura ->
            Tarjeta(asignatura.color, onClick = { navController.navigate("unidades/$i") }) {
                Text("${asignatura.emoji}  ${asignatura.nombre}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                val nota = prueba.puntajes[i]
                Text(if (nota == null) "Sin prueba" else "Prueba: $nota/3", color = Gris)
                LinearProgressIndicator(progress = { (nota ?: 0) / 3f }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

// unidades de una asignatura (UTP puede agregar más)
@Composable
fun UnidadesScreen(navController: NavController, viewModel: MaterialViewModel, indice: Int) {
    val asignatura = asignaturas[indice]

    // Trae del backend el material publicado
    LaunchedEffect(Unit) { viewModel.cargarMateriales(soloPublicados = true) }
    val lista = viewModel.unidades.filter { it.asignatura == asignatura.nombre }.sortedBy { it.numero }

    Pantalla(titulo = "${asignatura.emoji} ${asignatura.nombre}", onVolver = { navController.popBackStack() }) {
        Text("Elige una unidad", color = Gris)
        if (viewModel.cargando) CircularProgressIndicator()
        viewModel.mensaje?.let { Text(it, color = Rojo) }
        if (lista.isEmpty() && !viewModel.cargando) Text("Aún no hay unidades.", color = Gris)

        lista.forEach { unidad ->
            // Material publicado de esta unidad
            val materialUnidad = viewModel.materiales.filter {
                it.asignatura == asignatura.nombre && it.unidad == "Unidad ${unidad.numero}"
            }
            Tarjeta(asignatura.color, onClick = { navController.navigate("contenido/$indice") }) {
                Row {
                    Text("Unidad ${unidad.numero}", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    EtiquetaEstado(unidad.estado)
                }
                Text(unidad.nombre)
                if (materialUnidad.isEmpty()) {
                    Text("Sin material todavía", color = Gris, fontSize = 13.sp)
                }
                materialUnidad.forEach { material ->
                    TextButton(onClick = { navController.navigate("ver/${material.id}") }) {
                        Text("📄 ${material.titulo}")
                    }
                }
            }
        }
    }
}

// Contenido objetivos + explicación + ejemplo
@Composable
fun ContenidoScreen(navController: NavController, indice: Int) {
    val asignatura = asignaturas[indice]

    Pantalla(titulo = "${asignatura.emoji} ${asignatura.nombre}", onVolver = { navController.popBackStack() }) {
        Text("Objetivos asignados por tu profesor(a)", color = Gris)
        asignatura.objetivos.forEach { Text(it, fontSize = 17.sp, fontWeight = FontWeight.Bold) }

        Text(asignatura.oa, color = Gris, fontWeight = FontWeight.Bold)
        IconoAudio()
        Text(asignatura.explicacion, fontSize = 20.sp, lineHeight = 28.sp)

        Text("Ejemplo guiado", fontWeight = FontWeight.Bold)
        Tarjeta(AzulClaro) { Text(asignatura.ejemplo, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold) }

        BotonPrincipal("Ir a la prueba") { navController.navigate("prueba/$indice") }
    }
}

// Prueba 3 preguntas
@Composable
fun PruebaScreen(navController: NavController, viewModel: PruebaViewModel, indice: Int) {
    val estado by viewModel.estado.collectAsState()
    val asignatura = asignaturas[indice]
    LaunchedEffect(indice) { viewModel.reiniciar() }

    Pantalla(titulo = asignatura.nombre, onVolver = { navController.popBackStack() }) {
        Text("Prueba final · ${asignatura.oa}", color = Gris)
        IconoAudio("Escuchar instrucciones")

        asignatura.preguntas.forEachIndexed { n, pregunta ->
            Tarjeta {
                Text("${n + 1}. ${pregunta.texto}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                // Alternativas largas: una debajo de otra. Cortas: en fila.
                if (pregunta.opciones.any { it.length > 8 }) {
                    pregunta.opciones.forEach { op ->
                        Opcion(op, estado.elegidas[n] == op, Modifier.fillMaxWidth()) { viewModel.elegir(n, op) }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pregunta.opciones.forEach { op ->
                            Opcion(op, estado.elegidas[n] == op, Modifier.weight(1f)) { viewModel.elegir(n, op) }
                        }
                    }
                }
            }
        }

        // Se activa solo cuando respondió todas
        BotonPrincipal("Responder", habilitado = estado.elegidas.size == asignatura.preguntas.size) {
            viewModel.guardarPuntaje(indice)
            navController.navigate("resultado/$indice") { popUpTo("prueba/{indice}") { inclusive = true } }
        }
    }
}

// corrección automática
@Composable
fun ResultadoScreen(
    navController: NavController,
    viewModel: PruebaViewModel,
    materialViewModel: MaterialViewModel,
    indice: Int
) {
    val estado by viewModel.estado.collectAsState()
    val asignatura = asignaturas[indice]
    val buenas = viewModel.correctas(indice)
    val total = asignatura.preguntas.size

    Pantalla(titulo = "Resultado · ${asignatura.nombre}") {
        Text(
            "$buenas/$total",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            fontSize = 64.sp, fontWeight = FontWeight.ExtraBold,
            color = if (buenas == total) Verde else Color(0xFFB04A0C)
        )
        Text(
            if (buenas == total) "¡Excelente!" else "¡Muy bien!",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            fontSize = 28.sp, fontWeight = FontWeight.Bold
        )

        asignatura.preguntas.forEachIndexed { n, pregunta ->
            val elegida = estado.elegidas[n] ?: ""
            val bien = elegida == pregunta.correcta
            Tarjeta(if (bien) VerdeClaro else RojoClaro) {
                Text("${if (bien) "✅" else "❌"} ${n + 1}. ${pregunta.texto}", fontWeight = FontWeight.Bold)
                Text(
                    if (bien) "Tu respuesta: $elegida" else "Tú: $elegida · Era: ${pregunta.correcta}",
                    color = if (bien) Gris else Rojo
                )
                // Solo en las malas: pedir ayuda al profesor (o mostrar que ya se envió)
                if (!bien) {
                    val enviada = materialViewModel.consultas.any {
                        it.estudiante == Sesion.nombre && it.pregunta == pregunta.texto
                    }
                    if (enviada) {
                        Text("✅ Consulta enviada a tu profesor(a)", color = Verde, fontSize = 13.sp)
                    } else {
                        Button(
                            onClick = { navController.navigate("retro/$indice/$n") },
                            colors = ButtonDefaults.buttonColors(containerColor = Rojo),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("💬 Pedir ayuda al profesor") }
                    }
                }
            }
        }

        if (buenas < total) {
            OutlinedButton(
                onClick = { navController.navigate("prueba/$indice") { popUpTo("resultado/{indice}") { inclusive = true } } },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Volver a intentar") }
        }
        BotonPrincipal("Ir al inicio") { navController.popBackStack("inicio", inclusive = false) }
    }
}

// Material publicado viene del back
@Composable
fun MaterialesScreen(navController: NavController, viewModel: MaterialViewModel) {
    val context = LocalContext.current

    // Al entrar, pide al backend solo el material publicado por UTP
    LaunchedEffect(Unit) { viewModel.cargarMateriales(soloPublicados = true) }

    Pantalla(titulo = "Material", onVolver = { navController.popBackStack() }) {
        Text("Material autorizado por UTP", color = Gris)
        if (viewModel.cargando) CircularProgressIndicator()
        viewModel.mensaje?.let { Text(it, color = Rojo) }

        viewModel.materiales.forEach { material ->
            Tarjeta {
                Text(material.titulo, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("${material.asignatura} · ${material.unidad} · ${material.tipo}", color = Gris)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { navController.navigate("ver/${material.id}") }, modifier = Modifier.weight(1f)) {
                        Text("Ver")
                    }
                    Button(onClick = {
                        viewModel.descargar(material) {
                            Toast.makeText(context, "Descargado: ya puedes verlo sin internet", Toast.LENGTH_SHORT).show()
                        }
                    }, modifier = Modifier.weight(1f)) {
                        Text("⬇ Descargar")
                    }
                }
            }
        }
    }
}

@Composable
fun DescargasScreen(navController: NavController, viewModel: MaterialViewModel) {
    // Lee las descargas desde Room (dentro del teléfono)
    LaunchedEffect(Unit) { viewModel.cargarDescargas() }

    Pantalla(titulo = "Mis descargas", onVolver = { navController.popBackStack() }) {
        Text("✈️ Disponible sin conexión a internet", color = Verde, fontWeight = FontWeight.Bold)
        if (viewModel.descargas.isEmpty()) Text("Todavía no descargas material.", color = Gris)

        viewModel.descargas.forEach { descarga ->
            Tarjeta(onClick = { navController.navigate("ver_offline/${descarga.id}") }) {
                Text(descarga.titulo, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("${descarga.asignatura} · ${descarga.unidad} · ${descarga.tipo}", color = Gris)
                TextButton(onClick = { viewModel.borrarDescarga(descarga.id) }) { Text("Borrar descarga") }
            }
        }
    }
}

// Ver el material
@Composable
fun VerMaterialScreen(navController: NavController, material: Material?) {
    var elegida by remember { mutableStateOf("") }   // alternativa elegida en la actividad

    Pantalla(titulo = material?.titulo ?: "Material", onVolver = { navController.popBackStack() }) {
        if (material == null) {
            Text("No se encontró el material.", color = Gris)
        } else {
            Text("${material.asignatura} · ${material.unidad} · ${material.tipo}", color = Gris)
            IconoAudio()
            Text(material.contenido, fontSize = 20.sp, lineHeight = 28.sp)

            // Si es actividad: el estudiante responde y ve si acertó
            val pregunta = material.pregunta.orEmpty()
            if (pregunta.isNotBlank()) {
                Tarjeta {
                    Text("Actividad", color = Azul, fontWeight = FontWeight.Bold)
                    Text(pregunta, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    material.alternativas.orEmpty().split(",").map { it.trim() }.forEach { opcion ->
                        Opcion(opcion, elegida == opcion, Modifier.fillMaxWidth()) { elegida = opcion }
                    }
                    if (elegida != "") {
                        if (elegida == material.correcta) {
                            Text("✅ ¡Correcto!", color = Verde, fontWeight = FontWeight.Bold)
                        } else {
                            Text("❌ Intenta otra vez", color = Rojo, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// Pedir retroalimentación de UNA pregunta mala (la ve el docente en "Consultas de estudiantes")
@Composable
fun RetroalimentacionScreen(
    navController: NavController,
    pruebaViewModel: PruebaViewModel,
    materialViewModel: MaterialViewModel,
    indice: Int,
    numero: Int
) {
    val context = LocalContext.current
    val estado by pruebaViewModel.estado.collectAsState()
    val asignatura = asignaturas[indice]
    val pregunta = asignatura.preguntas[numero]
    val respuesta = estado.elegidas[numero] ?: "Sin respuesta"

    var comentario by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Pantalla(titulo = "Pedir retroalimentación", onVolver = { navController.popBackStack() }) {
        Text("${asignatura.emoji} ${asignatura.nombre} · para tu profesor(a)", color = Gris)

        // Solo la pregunta mala (sin mostrar la correcta: la explica el profesor)
        Tarjeta(RojoClaro) {
            Text("Pregunta", color = Gris, fontSize = 13.sp)
            Text(pregunta.texto, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Tu respuesta: $respuesta", color = Rojo)
        }

        CampoTexto(comentario, { comentario = it; error = null }, "¿Qué no entendiste?", error)
        Text("También puedes pedirle a un adulto que escriba por ti.", color = Gris, fontSize = 13.sp)

        BotonPrincipal("📨 Enviar al profesor") {
            if (comentario.isBlank()) {
                error = "Escribe tu duda"
            } else {
                materialViewModel.enviarConsulta(asignatura.nombre, pregunta.texto, respuesta, comentario.trim())
                Toast.makeText(context, "Tu profesor(a) te responderá pronto", Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            }
        }
    }
}
