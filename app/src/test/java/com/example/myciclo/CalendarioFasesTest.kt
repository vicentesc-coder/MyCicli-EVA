package com.example.myciclo

import com.example.myciclo.data.model.CalculadoraCiclo
import com.example.myciclo.data.model.Ciclo
import com.example.myciclo.data.model.FaseCiclo
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate

/** @author Vicente Sandoval */
class CalendarioFasesTest : StringSpec({

    val inicio11Noviembre = Ciclo(fechaInicio = "2026-11-11", duracionCiclo = 28, duracionPeriodo = 5)

    "el día de inicio del período debe ser el día 1, en fase menstrual" {
        val estado = CalculadoraCiclo.calcularEnCalendario(inicio11Noviembre, LocalDate.of(2026, 11, 11))!!
        estado.diaCiclo shouldBe 1
        estado.fase shouldBe FaseCiclo.MENSTRUAL
    }

    "los días anteriores al inicio también deben tener fase" {
        val estado = CalculadoraCiclo.calcularEnCalendario(inicio11Noviembre, LocalDate.of(2026, 11, 10))!!
        estado.diaCiclo shouldBe 28
        estado.fase shouldBe FaseCiclo.LUTEA
    }

    "las fases deben moverse al cambiar la fecha de inicio" {
        val inicio20Noviembre = inicio11Noviembre.copy(fechaInicio = "2026-11-20")
        val dia20 = LocalDate.of(2026, 11, 20)

        CalculadoraCiclo.calcularEnCalendario(inicio11Noviembre, dia20)!!.fase shouldBe FaseCiclo.FERTIL
        CalculadoraCiclo.calcularEnCalendario(inicio20Noviembre, dia20)!!.fase shouldBe FaseCiclo.MENSTRUAL
    }
})
