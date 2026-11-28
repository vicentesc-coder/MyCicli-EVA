package com.example.myciclo.repository

import com.example.myciclo.data.model.Configuracion
import com.example.myciclo.data.model.ConfiguracionDao

class ConfiguracionRepositorio(private val dao: ConfiguracionDao) {
    suspend fun obtenerConfiguracion(): Configuracion = dao.obtenerConfiguracion() ?: Configuracion()
    suspend fun guardarConfiguracion(configuracion: Configuracion) = dao.guardar(configuracion)
}
