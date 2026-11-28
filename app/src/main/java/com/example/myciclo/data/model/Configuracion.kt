package com.example.myciclo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "configuracion")
data class Configuracion(
    @PrimaryKey val id: Int = 1,
    val nombre: String = "",
    val apellido: String = "",
    val correo: String = "",
    val duracionCiclo: String = "",
    val avisoEvaVisto: Boolean = false
)
