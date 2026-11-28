package com.example.myciclo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fotos_eva")
data class FotoEva(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fecha: String,
    val ruta: String,
    val creadoEn: Long,
    val patron: String? = null,
    val idNube: Long? = null
)

enum class PatronEva(val etiqueta: String, val etiquetaCorta: String, val descripcion: String) {
    SIN_PATRON(
        "Sin helecho",
        "Sin helecho",
        "Puntos o burbujas sueltas, sin líneas. Fase no fértil."
    ),
    PARCIAL(
        "Helecho parcial",
        "Parcial",
        "Algunas líneas o ramas mezcladas con puntos. Te acercas a la ovulación."
    ),
    HELECHO(
        "Helecho marcado",
        "Marcado",
        "Ramas de helecho claras en casi toda la muestra. Día más fértil."
    );

    companion object {
        fun desdeTexto(texto: String?): PatronEva? = entries.firstOrNull { it.name == texto }
    }
}
