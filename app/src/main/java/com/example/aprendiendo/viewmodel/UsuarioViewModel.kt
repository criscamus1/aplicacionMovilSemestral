package com.example.aprendiendo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aprendiendo.model.UsuarioErrores
import com.example.aprendiendo.model.UsuarioUiState
import com.example.aprendiendo.remote.LoginRequest
import com.example.aprendiendo.remote.RegistroRequest
import com.example.aprendiendo.remote.RetrofitClient
import com.example.aprendiendo.remote.Sesion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Login y registro contra el BACKEND (Spring Boot + MySQL)
class UsuarioViewModel : ViewModel() {

    // Estado interno mutable
    private val _estado = MutableStateFlow(UsuarioUiState())

    // Estado expuesto para la UI
    val estado: StateFlow<UsuarioUiState> = _estado

    fun onNombreChange(valor: String) {
        _estado.update { it.copy(nombre = valor, errores = it.errores.copy(nombre = null)) }
    }

    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, errores = it.errores.copy(correo = null), mensaje = null) }
    }

    fun onClaveChange(valor: String) {
        _estado.update { it.copy(clave = valor, errores = it.errores.copy(clave = null), mensaje = null) }
    }

    fun onPerfilChange(valor: String) {
        _estado.update { it.copy(perfil = valor) }
    }

    // Validación del formulario (conNombre = true en registro)
    fun validarFormulario(conNombre: Boolean): Boolean {
        val estadoActual = _estado.value
        val errores = UsuarioErrores(
            nombre = if (conNombre && estadoActual.nombre.isBlank()) "Campo obligatorio" else null,
            correo = if (!estadoActual.correo.contains("@")) "Correo inválido" else null,
            clave = if (estadoActual.clave.length < 6) "Debe tener al menos 6 caracteres" else null
        )
        val hayErrores = listOfNotNull(errores.nombre, errores.correo, errores.clave).isNotEmpty()
        _estado.update { it.copy(errores = errores) }
        return !hayErrores
    }

    // LOGIN: le pregunta al backend. Si es correcto, guarda el token y el perfil.
    fun login(onExito: (perfil: String) -> Unit) {
        if (!validarFormulario(conNombre = false)) return
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensaje = null) }
            try {
                val respuesta = RetrofitClient.apiService.login(
                    LoginRequest(_estado.value.correo.trim(), _estado.value.clave)
                )
                val datos = respuesta.body()
                if (respuesta.isSuccessful && datos != null) {
                    // Guardamos la sesión: el token viaja en cada petición siguiente
                    Sesion.token = "Bearer ${datos.token}"
                    Sesion.nombre = datos.nombre
                    Sesion.perfil = datos.perfil
                    _estado.update {
                        it.copy(cargando = false, clave = "", nombreSesion = datos.nombre, perfilSesion = datos.perfil)
                    }
                    onExito(datos.perfil)
                } else {
                    _estado.update { it.copy(cargando = false, mensaje = "Correo o contraseña incorrectos") }
                }
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = "No se pudo conectar con el servidor") }
            }
        }
    }

    // REGISTRO: crea el usuario en MySQL a través del backend
    fun registrar(onExito: () -> Unit) {
        if (!validarFormulario(conNombre = true)) return
        val e = _estado.value
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, mensaje = null) }
            try {
                val respuesta = RetrofitClient.apiService.registrar(
                    RegistroRequest(e.nombre.trim(), e.correo.trim(), e.clave, e.perfil)
                )
                if (respuesta.isSuccessful) {
                    _estado.value = UsuarioUiState(correo = e.correo.trim())   // deja el correo listo para el login
                    onExito()
                } else {
                    _estado.update {
                        it.copy(cargando = false, errores = it.errores.copy(correo = "Ese correo ya está registrado"))
                    }
                }
            } catch (ex: Exception) {
                _estado.update { it.copy(cargando = false, mensaje = "No se pudo conectar con el servidor") }
            }
        }
    }

    // Cierra la sesión y limpia el formulario
    fun limpiar() {
        Sesion.cerrar()
        _estado.value = UsuarioUiState()
    }
}
