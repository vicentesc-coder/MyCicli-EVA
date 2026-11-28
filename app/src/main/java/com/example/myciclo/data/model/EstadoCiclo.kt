package com.example.myciclo.data.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class FaseCiclo(val nombre: String, val recomendaciones: List<String>) {
    MENSTRUAL(
        "Fase menstrual",
        listOf(
            "Descansa, hidrátate bien y escucha a tu cuerpo. Es normal sentir menos energía estos días.",
            "Un poco de calor en el abdomen y movimiento suave, como caminar o estirar, pueden aliviar las molestias.",
            "Incluye alimentos ricos en hierro, como legumbres y hojas verdes, para reponer energía.",
            "Date permiso para bajar el ritmo: dormir bien hoy es parte de cuidarte.",
            "Registra cómo te sientes: con el tiempo te ayudará a conocer mejor tu ciclo."
        )
    ),
    FOLICULAR(
        "Fase folicular",
        listOf(
            "Tu energía suele ir en aumento: buen momento para actividad física y nuevos proyectos.",
            "Aprovecha este impulso para entrenamientos más intensos o probar algo nuevo.",
            "Tu ánimo y concentración suelen mejorar: ideal para tareas que requieren foco.",
            "Buen momento para planificar la semana y organizar tus pendientes.",
            "Sigue con una alimentación variada y buena hidratación para acompañar tu energía."
        )
    ),
    FERTIL(
        "Ventana fértil",
        listOf(
            "Estás en tu ventana fértil estimada. Puedes usar EVA para observar el patrón de tu saliva.",
            "Es un buen día para tomar tu muestra con EVA y comparar el patrón con días anteriores.",
            "Tus niveles de estrógeno suelen estar altos: puedes notar más energía y mejor ánimo.",
            "Si buscas embarazo, estos son tus días con mayor probabilidad. Si no, considera protección.",
            "Observa los cambios de tu cuerpo estos días y regístralos junto a tus fotos de EVA."
        )
    ),
    LUTEA(
        "Fase lútea",
        listOf(
            "Puedes notar cansancio o cambios de ánimo. Prioriza el descanso y una alimentación equilibrada.",
            "Si tienes antojos, prefiere snacks con fibra y proteína, como frutos secos o yogur.",
            "Actividades suaves como yoga, pilates o caminar pueden ayudarte a sentirte mejor.",
            "Reduce la cafeína y la sal si notas hinchazón o sensibilidad en las mamas.",
            "Sé amable contigo: es normal sentirte más sensible en estos días."
        )
    )
}

enum class ProbabilidadEmbarazo(val etiqueta: String) {
    BAJA("Baja"),
    MEDIA("Media"),
    ALTA("Alta")
}

data class EstadoCiclo(
    val diaCiclo: Int,
    val duracionCiclo: Int,
    val fase: FaseCiclo,
    val probabilidad: ProbabilidadEmbarazo
)

object CalculadoraCiclo {
    /** @author Vicente Sandoval */
    fun diaOvulacion(duracionCiclo: Int): Int = (duracionCiclo - 14).coerceAtLeast(1)

    /** @author Vicente Sandoval */
    fun calcularEnCalendario(ciclo: Ciclo, fecha: LocalDate): EstadoCiclo? {
        if (ciclo.duracionCiclo <= 0) return null
        val diasAntesDelInicio = ChronoUnit.DAYS.between(fecha, LocalDate.parse(ciclo.fechaInicio))
        val ciclosHaciaAtras = if (diasAntesDelInicio > 0) {
            (diasAntesDelInicio + ciclo.duracionCiclo - 1) / ciclo.duracionCiclo
        } else {
            0
        }
        return calcular(ciclo, fecha.plusDays(ciclosHaciaAtras * ciclo.duracionCiclo))
    }

    fun calcular(ciclo: Ciclo, hoy: LocalDate = LocalDate.now()): EstadoCiclo? {
        val diasDesdeInicio = ChronoUnit.DAYS.between(LocalDate.parse(ciclo.fechaInicio), hoy)
        if (diasDesdeInicio < 0 || ciclo.duracionCiclo <= 0) return null

        val diaCiclo = (diasDesdeInicio % ciclo.duracionCiclo).toInt() + 1

        val diaOvulacion = diaOvulacion(ciclo.duracionCiclo)
        val inicioVentana = diaOvulacion - 5
        val finVentana = diaOvulacion + 1

        val fase = when {
            diaCiclo <= ciclo.duracionPeriodo -> FaseCiclo.MENSTRUAL
            diaCiclo < inicioVentana -> FaseCiclo.FOLICULAR
            diaCiclo <= finVentana -> FaseCiclo.FERTIL
            else -> FaseCiclo.LUTEA
        }

        val probabilidad = when (diaCiclo) {
            in (diaOvulacion - 2)..finVentana -> ProbabilidadEmbarazo.ALTA
            in inicioVentana until (diaOvulacion - 2) -> ProbabilidadEmbarazo.MEDIA
            else -> ProbabilidadEmbarazo.BAJA
        }

        return EstadoCiclo(diaCiclo, ciclo.duracionCiclo, fase, probabilidad)
    }
}
