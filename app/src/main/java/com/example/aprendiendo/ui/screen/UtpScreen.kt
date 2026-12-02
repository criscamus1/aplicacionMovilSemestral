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
import com.example.aprendiendo.model.historial
import com.example.aprendiendo.model.unidades
import com.example.aprendiendo.viewmodel.MaterialViewModel

// inicio
@Composable
fun UtpScreen(navController: NavController, viewModel: MaterialViewModel) {

    // Al entrar, trae del backend todo el material
    LaunchedEffect(Unit) { viewModel.cargarMateriales(soloPublicados = false) }

    val porAutorizar = viewModel.materiales.filter { it.estado == "En revisión" }
    val revisados = viewModel.materiales.filter { it.estado != "En revisión" }

    Pantalla(titulo = "Jefatura UTP") {
        Text("1.º Básico", color = Gris)

        // Menú
        BotonPrincipal("➕ Cargar material") { navController.navigate("material/nuevo") }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { navController.navigate("administrar") }, modifier = Modifier.weight(1f)) {
                Text("📚 Administrar")
            }
            OutlinedButton(onClick = { navController.navigate("historial") }, modifier = Modifier.weight(1f)) {
                Text("📜 Historial")
            }
        }

        if (viewModel.cargando) CircularProgressIndicator()
        viewModel.mensaje?.let { Text(it, color = Rojo) }
        // Material que espera autorización
        Text("Por autorizar (${porAutorizar.size})", fontSize = 19.sp, fontWeight = FontWeight.Bold)
        porAutorizar.forEach { material ->
            Tarjeta(onClick = { navController.navigate("revisar/${material.id}") }) {
                Row {
                    Text(material.titulo, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    EtiquetaEstado(material.estado.orEmpty())
                }
                Text("${material.asignatura} · ${material.unidad} · ${material.autor}", color = Gris, fontSize = 13.sp)
            }
        }

        // Todo lo demás
        Text("Revisado", fontSize = 19.sp, fontWeight = FontWeight.Bold)
        revisados.forEach { material ->
            Tarjeta(onClick = { navController.navigate("revisar/${material.id}") }) {
                Row {
                    Text(material.titulo, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    EtiquetaEstado(material.estado.orEmpty())
                }
                Text("${material.asignatura} · ${material.unidad} · ${material.autor}", color = Gris, fontSize = 13.sp)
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

    // Cambia el estado en el backend y vuelve a la lista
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
                            guardar("Rechazado")
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Rechazar") }
                }
                "Publicado" -> {
                    OutlinedButton(onClick = { guardar("Deshabilitado") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Deshabilitar")
                    }
                }
                else -> {   // Rechazado o Deshabilitado
                    BotonPrincipal("Volver a publicar") { guardar("Publicado") }
                }
            }
        }
    }
}

// administrar material
@Composable
fun AdministrarScreen(navController: NavController) {
    Pantalla(titulo = "Administrar", onVolver = { navController.popBackStack() }) {
        Text("Asignaturas y unidades · 1.º Básico", color = Gris)

        asignaturas.forEachIndexed { i, asignatura ->
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${asignatura.emoji} ${asignatura.nombre}", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    EtiquetaEstado("Habilitada")
                }
                unidades[i].forEach { unidad ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Unidad ${unidad.numero} · ${unidad.oa}", Modifier.weight(1f), fontSize = 14.sp)
                        TextButton(onClick = { navController.navigate("unidad/$i/${unidad.numero}") }) { Text("Editar") }
                    }
                }
                OutlinedButton(onClick = { navController.navigate("unidad/$i/0") }, modifier = Modifier.fillMaxWidth()) {
                    Text("➕ Agregar unidad")
                }
            }
        }
    }
}

// agregar o editar una unidad
@Composable
fun UnidadFormScreen(navController: NavController, indice: Int, numero: Int) {
    val context = LocalContext.current
    val aviso = { Toast.makeText(context, "Para una futura actualización", Toast.LENGTH_SHORT).show() }

    val unidad = unidades[indice].getOrNull(numero - 1)   // null = unidad nueva
    var nombre by remember { mutableStateOf("") }
    var oa by remember { mutableStateOf(unidad?.oa ?: "") }

    Pantalla(
        titulo = if (unidad == null) "Agregar unidad" else "Editar unidad ${unidad.numero}",
        onVolver = { navController.popBackStack() }
    ) {
        Text("Asignatura: ${asignaturas[indice].nombre}", color = Gris)
        CampoTexto(nombre, { nombre = it }, "Nombre de la unidad", null)
        CampoTexto(oa, { oa = it }, "Objetivo de aprendizaje", null)
        BotonPrincipal("Guardar unidad", onClick = aviso)
    }
}

// historial
@Composable
fun HistorialScreen(navController: NavController) {
    Pantalla(titulo = "Historial", onVolver = { navController.popBackStack() }) {
        Text("Modificaciones y aprobaciones", color = Gris)

        historial.forEach { cambio ->
            Tarjeta {
                Row {
                    Text(cambio.accion, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Text(cambio.fecha, color = Gris, fontSize = 13.sp)
                }
                Text(cambio.que)
                Text(cambio.quien, color = Gris, fontSize = 13.sp)
                if (cambio.observacion != "") Text("“${cambio.observacion}”", color = Gris, fontSize = 13.sp)
            }
        }
    }
}
