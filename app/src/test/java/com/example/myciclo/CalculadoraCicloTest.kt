package com.example.myciclo

import com.example.myciclo.data.model.CalculadoraCiclo
import com.example.myciclo.data.model.Ciclo
import com.example.myciclo.data.model.FaseCiclo
import com.example.myciclo.data.model.ProbabilidadEmbarazo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class CalculadoraCicloTest {
    private val inicio = LocalDate.of(2026, 10, 1)
    private val ciclo = Ciclo(id = 1, fechaInicio = inicio.toString(), duracionCiclo = 28, duracionPeriodo = 5)

    private fun estadoEnDia(dia: Long) = CalculadoraCiclo.calcular(ciclo, inicio.plusDays(dia - 1))!!

    @Test
    fun primerDia_esMenstrualYBaja() {
        val estado = estadoEnDia(1)
        assertEquals(1, estado.diaCiclo)
        assertEquals(FaseCiclo.MENSTRUAL, estado.fase)
        assertEquals(ProbabilidadEmbarazo.BAJA, estado.probabilidad)
    }

    @Test
    fun folicular_antesDeLaVentana() {
        assertEquals(FaseCiclo.FOLICULAR, estadoEnDia(8).fase)
        assertEquals(ProbabilidadEmbarazo.BAJA, estadoEnDia(8).probabilidad)
    }

    @Test
    fun ventanaFertil_mediaYAlta() {
        assertEquals(ProbabilidadEmbarazo.MEDIA, estadoEnDia(9).probabilidad)
        assertEquals(ProbabilidadEmbarazo.MEDIA, estadoEnDia(11).probabilidad)
        assertEquals(ProbabilidadEmbarazo.ALTA, estadoEnDia(12).probabilidad)
        assertEquals(ProbabilidadEmbarazo.ALTA, estadoEnDia(14).probabilidad)
        assertEquals(ProbabilidadEmbarazo.ALTA, estadoEnDia(15).probabilidad)
        assertEquals(FaseCiclo.FERTIL, estadoEnDia(14).fase)
    }

    @Test
    fun lutea_despuesDeLaVentana() {
        assertEquals(FaseCiclo.LUTEA, estadoEnDia(16).fase)
        assertEquals(ProbabilidadEmbarazo.BAJA, estadoEnDia(28).probabilidad)
    }

    @Test
    fun despuesDeUnCicloCompleto_vuelveAlDiaUno() {
        assertEquals(1, estadoEnDia(29).diaCiclo)
        assertEquals(3, estadoEnDia(59).diaCiclo)
    }

    @Test
    fun fechaFutura_noTieneEstado() {
        assertNull(CalculadoraCiclo.calcular(ciclo, inicio.minusDays(1)))
    }
}
