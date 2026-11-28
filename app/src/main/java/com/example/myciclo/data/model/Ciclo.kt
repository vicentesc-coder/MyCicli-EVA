package com.example.myciclo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ciclos")
data class Ciclo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fechaInicio: String,
    val duracionCiclo: Int = 28,
    val duracionPeriodo: Int = 5
)
