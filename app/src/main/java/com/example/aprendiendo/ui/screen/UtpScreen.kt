package com.example.aprendiendo.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.aprendiendo.model.asignaturas
import com.example.aprendiendo.viewmodel.MaterialViewModel

// Cuadrito con un número grande (resumen). También lo usa el docente.
@Composable
fun Contador(numero: Int, texto: String, color: Color, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(color).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("$numero", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text(texto, fontSize = 12.sp, color = Gris)
    }
}

// inicio
@Composable
fun UtpScreen(navController: NavController, viewModel: MaterialViewModel) {

    // Al entrar, trae del backend todo el material
    LaunchedEffect(Unit) { viewModel.cargarMateriales(soloPublicados = false) }

    val porAutorizar = viewModel.materiales.filter { it.estado == "En revisión" }
    val revisados = viewModel.materiales.filter { it.estado != "En revisión" }
    val publicados = viewModel.materiales.count { it.estado == "Publicado" }
    val rechazados = viewModel.materiales.count { it.estado == "Rechazado" || it.estado == "Deshabilitado" }
    val nuevos = viewModel.cambiosNuevos()   // contador del botón Historial

    Pantalla(titulo = "Jefatura UTP") {
        Text("1.º Básico · Escuela Escritora Marcela Paz", color = Gris)

        // Resumen
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Contador(porAutorizar.size, "Por autorizar", AzulClaro, Modifier.weight(1f))
            Contador(publicados, "Publicados", VerdeClaro, Modifier.weight(1f))
            Contador(rechazados, "Rechazados", RojoClaro, Modifier.weight(1f))
        }

        // Menú
        BotonPrincipal("➕ Cargar material") { navController.navigate("material/nuevo") }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { navController.navigate("administrar") }, modifier = Modifier.weight(1f)) {
                Text("📚 Unidades")
            }
            // Botón Historial con contador rojo de cambios nuevos
            Box(Modifier.weight(1f)) {
                OutlinedButton(onClick = { navController.navigate("historial") }, modifier = Modifier.fillMaxWidth()) {
                    Text("📜 Historial")
                }
                if (nuevos > 0) {
                    Text(
                        "$nuevos",
                        color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-6).dp)
                            .background(Rojo, CircleShape)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
        if (nuevos > 0) {
            Text("$nuevos cambios nuevos en el historial", color = Rojo, fontSize = 12.sp)
        }
        TextButton(onClick = { viewModel.cargarMateriales(soloPublicados = false) }) { Text("🔄 Actualizar") }

        if (viewModel.cargando) CircularProgressIndicator()
        viewModel.mensaje?.let { Text(it, color = Rojo) }

        // Material que espera autorización (destacado en azul)
        Text("Por autorizar (${porAutorizar.size})", fontSize = 19.sp, fontWeight = FontWeight.Bold)
        if (porAutorizar.isEmpty()) Text("No hay material pendiente 🎉", color = Gris)
        porAutorizar.forEach { material ->
            Tarjeta(AzulClaro, onClick = { navController.navigate("revisar/${material.id}") }) {
                Row {
                    Text(material.titulo, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    EtiquetaEstado(material.estado.orEmpty())
                }
                Text("${material.asignatura} · ${material.unidad} · ${material.autor}", color = Gris, fontSize = 13.sp)
                Text("Toca para revisar ›", color = Azul, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Todo lo demás
        Text("Revisado (${revisados.size})", fontSize = 19.sp, fontWeight = FontWeight.Bold)
        revisados.forEach { material ->
            Tarjeta(onClick = { navController.navigate("revisar/${material.id}") }) {
                Row {
                    Text(material.titulo, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    EtiquetaEstado(material.estado.orEmpty())
                }
                Text("${material.asignatura} · ${material.unidad} · ${material.autor}", color = Gris, fontSize = 13.sp)
                material.observacion?.let { if (it.isNotBlank()) Text("Obs.: “$it”", color = Gris, fontSize = 13.sp) }
            }
        }
    }
}

// Revisar y autorizar el material
@Composable
fun RevisarMaterialScreen(navController: NavController, viewModel: MaterialViewModel, id: Long) {
    val context = LocalContext.current
    val material = viewModel.materiales.find { it.id == id }
    var observacion by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmar by remember { mutableStateOf<String?>(null) }   // "Rechazado" o "Deshabilitado" = mostrar diálogo

    // Cambia el estado en el backend (queda en el historial) y vuelve a la lista
    fun guardar(nuevoEstado: String) {
        viewModel.cambiarEstado(id, nuevoEstado, observacion) {
            Toast.makeText(context, "Material $nuevoEstado", Toast.LENGTH_SHORT).show()
            viewModel.cargarMateriales(soloPublicados = false)
            navController.popBackStack()
        }
    }

    Pantalla(titulo = "Revisar material", onVolver = { navController.popBackStack() }) {
        if (material == null) {
            Text("No se encontró el material.", color = Gris)
        } else {
            Text(material.titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            EtiquetaEstado(material.estado.orEmpty())

            Tarjeta {
                Text("${material.asignatura} · ${material.unidad} · ${material.tipo}", fontWeight = FontWeight.Bold)
                Text("Cargado por: ${material.autor}", color = Gris)
            }
            Tarjeta {
                Text(material.contenido)
                if (!material.pregunta.isNullOrBlank()) {
                    Text("Pregunta: ${material.pregunta}", fontWeight = FontWeight.Bold)
                    Text("Alternativas: ${material.alternativas}")
                    Text("Respuesta correcta: ${material.correcta}", color = Verde, fontWeight = FontWeight.Bold)
                }
            }

            CampoTexto(observacion, { observacion = it; error = null }, "Observación", null)
            error?.let { Text(it, color = Rojo) }
            viewModel.mensaje?.let { Text(it, color = Rojo) }

            // Los botones cambian según el estado
            when (material.estado) {
                "En revisión" -> {
                    BotonPrincipal("Autorizar y publicar") { guardar("Publicado") }
                    OutlinedButton(onClick = {
                        if (observacion.isBlank()) {
                            error = "Escribe una observación para rechazar"
                        } else {
                            confirmar = "Rechazado"     // primero pregunta
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Rechazar") }
                }
                "Publicado" -> {
                    OutlinedButton(onClick = { confirmar = "Deshabilitado" }, modifier = Modifier.fillMaxWidth()) {
                        Text("Deshabilitar")
                    }
                }
                else -> {   // Rechazado o Deshabilitado
                    BotonPrincipal("Volver a publicar") { guardar("Publicado") }
                }
            }

            // Diálogo de confirmación antes de rechazar o deshabilitar
            confirmar?.let { nuevoEstado ->
                val rechazar = nuevoEstado == "Rechazado"
                AlertDialog(
                    onDismissRequest = { confirmar = null },
                    title = { Text(if (rechazar) "¿Rechazar material?" else "¿Deshabilitar material?") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                if (rechazar) "“${material.titulo}” volverá al docente con tu observación."
                                else "“${material.titulo}” dejará de verse para los estudiantes."
                            )
                            if (observacion.isNotBlank()) {
                                Text("Observación: “$observacion”", color = Gris, fontSize = 13.sp)
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                confirmar = null
                                guardar(nuevoEstado)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Rojo)
                        ) { Text(if (rechazar) "Rechazar" else "Deshabilitar") }
                    },
                    dismissButton = {
                        TextButton(onClick = { confirmar = null }) { Text("Cancelar") }
                    }
                )
            }
        }
    }
}

// Unidades de cada asignatura
@Composable
fun AdministrarScreen(navController: NavController, viewModel: MaterialViewModel) {
    Pantalla(titulo = "Unidades", onVolver = { navController.popBackStack() }) {
        Text("Asignaturas y unidades · 1.º Básico", color = Gris)

        asignaturas.forEachIndexed { i, asignatura ->
            val lista = viewModel.unidades.filter { it.asignatura == asignatura.nombre }.sortedBy { it.numero }
            Tarjeta(asignatura.color) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${asignatura.emoji} ${asignatura.nombre}", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Text("${lista.size} unidades", color = Gris, fontSize = 13.sp)
                }
                lista.forEach { unidad ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Unidad ${unidad.numero} · ${unidad.nombre}", Modifier.weight(1f), fontSize = 14.sp)
                        EtiquetaEstado(unidad.estado)
                    }
                }
                OutlinedButton(onClick = { navController.navigate("unidad/$i") }, modifier = Modifier.fillMaxWidth()) {
                    Text("➕ Agregar unidad")
                }
            }
        }
    }
}

// Agregar una unidad (la ve el estudiante y queda en el historial)
@Composable
fun UnidadFormScreen(navController: NavController, viewModel: MaterialViewModel, indice: Int) {
    val context = LocalContext.current
    val asignatura = asignaturas[indice]
    val siguiente = viewModel.unidades.count { it.asignatura == asignatura.nombre } + 1

    var nombre by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Pantalla(titulo = "Agregar unidad", onVolver = { navController.popBackStack() }) {
        Text("${asignatura.emoji} ${asignatura.nombre} · será la Unidad $siguiente", color = Gris)
        CampoTexto(nombre, { nombre = it; error = null }, "Nombre u objetivo (ej: OA 9 · Restar hasta 10)", error)
        Text("El estudiante la verá al entrar a ${asignatura.nombre}.", color = Gris, fontSize = 13.sp)

        BotonPrincipal("Guardar unidad") {
            if (nombre.isBlank()) {
                error = "Escribe el nombre de la unidad"
            } else {
                viewModel.crearUnidad(asignatura.nombre, nombre.trim())
                Toast.makeText(context, "Unidad creada", Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            }
        }
    }
}

// Historial: lo más reciente arriba (incluye lo recién rechazado o autorizado)
@Composable
fun HistorialScreen(navController: NavController, viewModel: MaterialViewModel) {
    // Cuántos eran nuevos al entrar (para marcarlos) y luego el contador vuelve a 0
    val nuevosAlEntrar = remember { viewModel.historial.size - viewModel.historialVisto }
    LaunchedEffect(Unit) { viewModel.marcarHistorialVisto() }

    Pantalla(titulo = "Historial", onVolver = { navController.popBackStack() }) {
        Text("Cargas, autorizaciones, rechazos y unidades nuevas", color = Gris)

        viewModel.historial.forEachIndexed { i, cambio ->
            val color = when (cambio.accion) {
                "Publicado" -> VerdeClaro
                "Rechazado", "Deshabilitado" -> RojoClaro
                "Unidad creada" -> AzulClaro
                else -> FondoGris
            }
            Tarjeta(color) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EtiquetaEstado(cambio.accion)
                    if (i < nuevosAlEntrar) {
                        Text("  NUEVO", color = Rojo, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.weight(1f))
                    Text(cambio.fecha, color = Gris, fontSize = 13.sp)
                }
                Text(cambio.que, fontWeight = FontWeight.Bold)
                Text("Por: ${cambio.quien}", color = Gris, fontSize = 13.sp)
                if (cambio.observacion.isNotBlank()) Text("“${cambio.observacion}”", color = Gris, fontSize = 13.sp)
            }
        }
    }
}
