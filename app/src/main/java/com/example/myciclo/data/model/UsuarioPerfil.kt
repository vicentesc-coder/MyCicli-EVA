package com.example.myciclo.data.model

data class UsuarioPerfil(
    val nombre: String = "",
    val apellido: String = "",
    val correo: String = "",
    val contraseña: String = "",
    val objetivoPrincipal: String = "",
    val duracionPromedioCiclo: String = "",
    val observaciones: String = "",
    val onboardingCompletado: Boolean = false
)