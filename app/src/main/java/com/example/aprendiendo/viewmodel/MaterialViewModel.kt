package com.example.aprendiendo.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aprendiendo.data.AppDatabase
import com.example.aprendiendo.data.MaterialDescargado
import com.example.aprendiendo.remote.EstadoRequest
import com.example.aprendiendo.remote.Material
import com.example.aprendiendo.remote.RetrofitClient
import com.example.aprendiendo.remote.Sesion
import kotlinx.coroutines.launch

// Material: se carga y autoriza en el BACKEND, y se descarga al teléfono (Room) para verlo sin internet.
// AndroidViewModel porque Room necesita el contexto de la aplicación.
class MaterialViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.obtener(application).descargaDao()

    // Estado para la UI (igual que la guía de Retrofit: mutableStateOf)
    var materiales by mutableStateOf<List<Material>>(emptyList())
    var descargas by mutableStateOf<List<MaterialDescargado>>(emptyList())
    var cargando by mutableStateOf(false)
    var mensaje by mutableStateOf<String?>(null)

    // Estudiante: solo lo publicado · Docente y UTP: todo
    fun cargarMateriales(soloPublicados: Boolean) {
        viewModelScope.launch {
            cargando = true
            mensaje = null
            try {
                val respuesta = if (soloPublicados) {
                    RetrofitClient.apiService.getPublicados(Sesion.token)
                } else {
                    RetrofitClient.apiService.getMateriales(Sesion.token)
                }
                if (respuesta.isSuccessful) {
                    materiales = respuesta.body() ?: emptyList()
                } else {
                    mensaje = "Error al cargar el material: ${respuesta.code()}"
                }
            } catch (e: Exception) {
                mensaje = "Sin conexión con el servidor"
            } finally {
                cargando = false
            }
        }
    }

    // Docente y UTP: cargar material nuevo
    fun crearMaterial(material: Material, onExito: () -> Unit) {
        viewModelScope.launch {
            cargando = true
            mensaje = null
            try {
                val respuesta = RetrofitClient.apiService.crearMaterial(Sesion.token, material)
                if (respuesta.isSuccessful) {
                    onExito()
                } else {
                    mensaje = "Error al guardar: ${respuesta.code()}"
                }
            } catch (e: Exception) {
                mensaje = "Sin conexión con el servidor"
            } finally {
                cargando = false
            }
        }
    }

    // UTP: autorizar (Publicado), rechazar o deshabilitar
    fun cambiarEstado(id: Long, estado: String, observacion: String, onExito: () -> Unit) {
        viewModelScope.launch {
            cargando = true
            mensaje = null
            try {
                val respuesta = RetrofitClient.apiService.cambiarEstado(Sesion.token, id, EstadoRequest(estado, observacion))
                if (respuesta.isSuccessful) {
                    onExito()
                } else {
                    mensaje = "Error al actualizar: ${respuesta.code()}"
                }
            } catch (e: Exception) {
                mensaje = "Sin conexión con el servidor"
            } finally {
                cargando = false
            }
        }
    }

    // DESCARGAR: guarda el material en el teléfono para verlo sin internet
    fun descargar(material: Material, onExito: () -> Unit) {
        viewModelScope.launch {
            dao.guardar(
                MaterialDescargado(
                    id = material.id ?: 0,
                    titulo = material.titulo,
                    asignatura = material.asignatura,
                    unidad = material.unidad,
                    tipo = material.tipo,
                    contenido = material.contenido,
                    pregunta = material.pregunta.orEmpty(),
                    alternativas = material.alternativas.orEmpty(),
                    correcta = material.correcta.orEmpty()
                )
            )
            descargas = dao.todas()
            onExito()
        }
    }

    // Lee las descargas guardadas (funciona sin internet)
    fun cargarDescargas() {
        viewModelScope.launch { descargas = dao.todas() }
    }

    fun borrarDescarga(id: Long) {
        viewModelScope.launch {
            dao.borrar(id)
            descargas = dao.todas()
        }
    }
}
