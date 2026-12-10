package com.example.aprendiendo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.aprendiendo.data.comoMaterial
import com.example.aprendiendo.remote.Sesion
import com.example.aprendiendo.ui.screen.*
import com.example.aprendiendo.viewmodel.MaterialViewModel
import com.example.aprendiendo.viewmodel.PruebaViewModel
import com.example.aprendiendo.viewmodel.UsuarioViewModel

@Composable    // Scaffold -> AppNavegar -> pantallas
fun AppNavegar(
    modifier: Modifier,
    navController: NavHostController,
    usuarioViewModel: UsuarioViewModel,
    pruebaViewModel: PruebaViewModel,
    materialViewModel: MaterialViewModel
) {
    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier
    ) {
        // ---------- Acceso (libre) ----------
        composable("login") { LoginScreen(navController, usuarioViewModel) }
        composable("registro") { RegistroScreen(navController, usuarioViewModel) }

        // ---------- Estudiante ----------
        composable("inicio") {
            Protegida(navController, "Estudiante") { InicioScreen(navController, usuarioViewModel, pruebaViewModel) }
        }
        composable("unidades/{indice}") {
            val indice = leerIndice(it)
            Protegida(navController, "Estudiante") { UnidadesScreen(navController, materialViewModel, indice) }
        }
        composable("contenido/{indice}") {
            val indice = leerIndice(it)
            Protegida(navController, "Estudiante") { ContenidoScreen(navController, indice) }
        }
        composable("prueba/{indice}") {
            val indice = leerIndice(it)
            Protegida(navController, "Estudiante") { PruebaScreen(navController, pruebaViewModel, indice) }
        }
        composable("resultado/{indice}") {
            val indice = leerIndice(it)
            Protegida(navController, "Estudiante") { ResultadoScreen(navController, pruebaViewModel, materialViewModel, indice) }
        }
        composable("retro/{indice}/{numero}") {
            val indice = leerIndice(it)
            val numero = it.arguments?.getString("numero")?.toInt() ?: 0
            Protegida(navController, "Estudiante") {
                RetroalimentacionScreen(navController, pruebaViewModel, materialViewModel, indice, numero)
            }
        }
        composable("materiales") {
            Protegida(navController, "Estudiante") { MaterialesScreen(navController, materialViewModel) }
        }
        composable("descargas") {
            Protegida(navController, "Estudiante") { DescargasScreen(navController, materialViewModel) }
        }
        composable("ver/{indice}") {
            val id = leerIndice(it).toLong()
            Protegida(navController, "Estudiante") {
                VerMaterialScreen(navController, materialViewModel.materiales.find { m -> m.id == id })
            }
        }
        composable("ver_offline/{indice}") {
            val id = leerIndice(it).toLong()
            Protegida(navController, "Estudiante") {
                VerMaterialScreen(navController, materialViewModel.descargas.find { d -> d.id == id }?.comoMaterial())
            }
        }

        // ---------- Docente ----------
        composable("docente") {
            Protegida(navController, "Docente") { DocenteScreen(navController, usuarioViewModel, materialViewModel) }
        }
        composable("informe/{indice}") {
            val indice = leerIndice(it)
            Protegida(navController, "Docente") { InformeScreen(navController, indice) }
        }

        // ---------- Docente y UTP ----------
        composable("material/nuevo") {
            Protegida(navController, "Docente", "UTP") { MaterialFormScreen(navController, materialViewModel) }
        }

        // ---------- UTP ----------
        composable("utp") {
            Protegida(navController, "UTP") { UtpScreen(navController, materialViewModel) }
        }
        composable("revisar/{indice}") {
            val id = leerIndice(it).toLong()
            Protegida(navController, "UTP") { RevisarMaterialScreen(navController, materialViewModel, id) }
        }
        composable("administrar") {
            Protegida(navController, "UTP") { AdministrarScreen(navController, materialViewModel) }
        }
        composable("unidad/{indice}") {
            val indice = leerIndice(it)
            Protegida(navController, "UTP") { UnidadFormScreen(navController, materialViewModel, indice) }
        }
        composable("historial") {
            Protegida(navController, "UTP") { HistorialScreen(navController, materialViewModel) }
        }
    }
}

// la pantalla solo se muestra si hay sesión y el perfil que inició sesión tiene permiso. Si no, vuelve al login.
@Composable
fun Protegida(navController: NavHostController, vararg perfiles: String, contenido: @Composable () -> Unit) {
    if (Sesion.token.isNotEmpty() && Sesion.perfil in perfiles) {
        contenido()
    } else {
        LaunchedEffect(Unit) {
            navController.navigate("login") { popUpTo(navController.graph.id) { inclusive = true } }
        }
    }
}

// Lee el número que viene en la ruta (ej: "prueba/2" -> 2)
private fun leerIndice(entrada: NavBackStackEntry): Int =
    entrada.arguments?.getString("indice")?.toInt() ?: 0
