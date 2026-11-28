package com.example.myciclo.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    private val _itemSeleccionado = MutableStateFlow(savedStateHandle.get<Int>(KEY_ITEM_SELECCIONADO) ?: 0)
    val itemSeleccionado: StateFlow<Int> = _itemSeleccionado.asStateFlow()

    private val _mostrarAjustes = MutableStateFlow(false)
    val mostrarAjustes: StateFlow<Boolean> = _mostrarAjustes.asStateFlow()

    fun seleccionarItem(index: Int) {
        _itemSeleccionado.value = index
        savedStateHandle[KEY_ITEM_SELECCIONADO] = index
        _mostrarAjustes.value = false
    }

    fun abrirAjustes() {
        _mostrarAjustes.value = true
    }

    fun cerrarAjustes() {
        _mostrarAjustes.value = false
    }

    private companion object {
        const val KEY_ITEM_SELECCIONADO = "item_seleccionado"
    }
}
