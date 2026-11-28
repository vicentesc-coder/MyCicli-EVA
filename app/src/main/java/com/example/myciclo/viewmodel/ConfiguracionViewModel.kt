package com.example.myciclo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myciclo.repository.ConfiguracionRepositorio
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConfiguracionViewModel(private val repositorio: ConfiguracionRepositorio) : ViewModel() {

    private val _estado = MutableStateFlow(ConfiguracionUIState())
    val estado: StateFlow<ConfiguracionUIState> = _estado.asStateFlow()

    private val _mostrarMensaje = MutableStateFlow(false)
    val mostrarMensaje: StateFlow<Boolean> = _mostrarMensaje.asStateFlow()

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            val configuracion = repositorio.obtenerConfiguracion()
            _estado.update {
                it.copy(
                    nombre = configuracion.nombre,
                    apellido = configuracion.apellido,
                    correo = configuracion.correo,
                    duracionCiclo = configuracion.duracionCiclo
                )
            }
        }
    }

    fun onNombreChange(valor: String) {
        _estado.update { it.copy(nombre = valor, errores = it.errores.copy(nombre = null)) }
    }

    fun onApellidoChange(valor: String) {
        _estado.update { it.copy(apellido = valor, errores = it.errores.copy(apellido = null)) }
    }

    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, errores = it.errores.copy(correo = null)) }
    }

    fun onDuracionCicloChange(valor: String) {
        _estado.update { it.copy(duracionCiclo = valor, errores = it.errores.copy(duracionCiclo = null)) }
    }

    fun validarFormulario(): Boolean {
        val estadoActual = _estado.value
        val duracion = estadoActual.duracionCiclo.toIntOrNull()
        val errores = ConfiguracionErrores(
            nombre = if (estadoActual.nombre.isBlank()) "NO PUEDE ESTAR VACÍO" else null,
            apellido = if (estadoActual.apellido.isBlank()) "NO PUEDE ESTAR VACÍO" else null,
            correo = if (!estadoActual.correo.contains("@") || !estadoActual.correo.contains(".")) "CORREO INVÁLIDO" else null,
            duracionCiclo = if (duracion == null || duracion < 21 || duracion > 40) "DEBE SER UN NÚMERO ENTRE 21 Y 40" else null
        )

        val hayErrores = listOfNotNull(
            errores.nombre,
            errores.apellido,
            errores.correo,
            errores.duracionCiclo
        ).isNotEmpty()

        _estado.update { it.copy(errores = errores) }
        return !hayErrores
    }

    fun guardarConfiguracion() {
        val estadoActual = _estado.value
        if (validarFormulario()) {
            viewModelScope.launch {
                val configuracion = repositorio.obtenerConfiguracion()
                repositorio.guardarConfiguracion(
                    configuracion.copy(
                        nombre = estadoActual.nombre.trim(),
                        apellido = estadoActual.apellido.trim(),
                        correo = estadoActual.correo.trim(),
                        duracionCiclo = estadoActual.duracionCiclo
                    )
                )
                _mostrarMensaje.value = true
                delay(2000)
                _mostrarMensaje.value = false
            }
        }
    }
}
