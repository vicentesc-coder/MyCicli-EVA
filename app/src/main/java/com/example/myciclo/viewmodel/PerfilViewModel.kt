package com.example.myciclo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myciclo.data.model.UsuarioPerfil
import com.example.myciclo.repository.PerfilRepositorio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PerfilViewModel(application: Application) : AndroidViewModel(application) {
    private val repositorio = PerfilRepositorio(application)

    private val _perfil = MutableStateFlow(UsuarioPerfil())
    val perfil: StateFlow<UsuarioPerfil> = _perfil.asStateFlow()

    private val _cargado = MutableStateFlow(false)
    val cargado: StateFlow<Boolean> = _cargado.asStateFlow()

    init {
        cargarPerfil()
    }

    fun registrarUsuario(nombre: String, apellido: String, correo: String, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val nuevoPerfil = UsuarioPerfil(
                nombre = nombre,
                apellido = apellido,
                correo = correo,
                contraseña = password,
                onboardingCompletado = true
            )

            repositorio.guardarPerfil(nuevoPerfil)

            _perfil.value = nuevoPerfil
        }
    }
    fun cargarPerfil() {
        viewModelScope.launch(Dispatchers.IO) {
            val datos = repositorio.obtenerPerfil()
            _perfil.value = datos
            _cargado.value = true
        }
    }

    fun guardarDatosPerfil(
        nombre: String,
        apellido: String,
        correo: String,
        objetivo: String,
        duracionCiclo: String,
        obs: String,
        completado: Boolean
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val nuevoPerfil = UsuarioPerfil(
                nombre = nombre,
                apellido = apellido,
                correo = correo,
                objetivoPrincipal = objetivo,
                duracionPromedioCiclo = duracionCiclo,
                observaciones = obs,
                onboardingCompletado = completado
            )
            repositorio.guardarPerfil(nuevoPerfil)

            _perfil.value = nuevoPerfil
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch(Dispatchers.IO) {
            val perfilVacio = UsuarioPerfil()
            repositorio.guardarPerfil(perfilVacio)
            _perfil.value = perfilVacio
        }
    }
}