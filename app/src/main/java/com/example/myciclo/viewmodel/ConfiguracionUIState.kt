package com.example.myciclo.viewmodel

data class ConfiguracionUIState(
    val nombre: String = "",
    val apellido: String = "",
    val correo: String = "",
    val duracionCiclo: String = "",
    val errores: ConfiguracionErrores = ConfiguracionErrores()
)
