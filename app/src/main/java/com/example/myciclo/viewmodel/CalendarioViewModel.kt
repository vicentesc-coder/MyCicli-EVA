package com.example.myciclo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myciclo.data.model.CalculadoraCiclo
import com.example.myciclo.data.model.Ciclo
import com.example.myciclo.data.model.EstadoCiclo
import com.example.myciclo.data.model.FaseCiclo
import com.example.myciclo.repository.CicloRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class CalendarioViewModel(private val repositorio: CicloRepositorio) : ViewModel() {

    private val _ciclos = MutableStateFlow<List<Ciclo>>(emptyList())
    val ciclos: StateFlow<List<Ciclo>> = _ciclos.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _ciclos.value = repositorio.obtenerTodos()
        }
    }

    fun faseParaFecha(fecha: LocalDate): FaseCiclo? = estadoParaFecha(fecha)?.fase

    /** @author Vicente Sandoval */
    fun estadoParaFecha(fecha: LocalDate): EstadoCiclo? {
        val ciclo = _ciclos.value.firstOrNull() ?: return null
        return CalculadoraCiclo.calcularEnCalendario(ciclo, fecha)
    }

    fun registrarInicioPeriodo(fecha: LocalDate, duracionCiclo: Int, duracionPeriodo: Int) {
        viewModelScope.launch {
            repositorio.insertar(
                Ciclo(
                    fechaInicio = fecha.toString(),
                    duracionCiclo = duracionCiclo,
                    duracionPeriodo = duracionPeriodo
                )
            )
            cargar()
        }
    }
}
