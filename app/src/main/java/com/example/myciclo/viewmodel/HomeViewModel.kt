package com.example.myciclo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myciclo.data.model.CalculadoraCiclo
import com.example.myciclo.data.model.EstadoCiclo
import com.example.myciclo.repository.CicloRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    data object Cargando : HomeUiState
    data object SinCiclo : HomeUiState
    data class ConCiclo(val estado: EstadoCiclo, val recomendacion: String) : HomeUiState
}

class HomeViewModel(private val repositorio: CicloRepositorio) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Cargando)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            val ciclo = repositorio.obtenerUltimoCiclo()
            val estado = ciclo?.let { CalculadoraCiclo.calcular(it) }
            _uiState.value = if (estado == null) {
                HomeUiState.SinCiclo
            } else {
                HomeUiState.ConCiclo(estado, elegirRecomendacion(estado))
            }
        }
    }

    private fun elegirRecomendacion(estado: EstadoCiclo): String {
        val anterior = (_uiState.value as? HomeUiState.ConCiclo)?.recomendacion
        return estado.fase.recomendaciones
            .filter { it != anterior }
            .ifEmpty { estado.fase.recomendaciones }
            .random()
    }
}
