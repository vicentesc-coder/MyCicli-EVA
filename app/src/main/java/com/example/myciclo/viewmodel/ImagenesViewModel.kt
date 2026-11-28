package com.example.myciclo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myciclo.data.model.ImagenS3
import com.example.myciclo.repository.ImagenRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** @author Vicente Sandoval */
data class ImagenesUiState(
    val cargando: Boolean = true,
    val imagenes: List<ImagenS3> = emptyList(),
    val error: String? = null
)

/** @author Vicente Sandoval */
class ImagenesViewModel(private val repositorio: ImagenRepositorio = ImagenRepositorio()) : ViewModel() {

    private val _uiState = MutableStateFlow(ImagenesUiState())
    val uiState: StateFlow<ImagenesUiState> = _uiState.asStateFlow()

    init {
        cargarImagenes()
    }

    fun cargarImagenes() {
        _uiState.value = ImagenesUiState(cargando = true)
        viewModelScope.launch {
            try {
                _uiState.value = ImagenesUiState(cargando = false, imagenes = repositorio.obtenerImagenes())
            } catch (e: Exception) {
                _uiState.value = ImagenesUiState(cargando = false, error = "No se pudieron cargar las imágenes: ${e.localizedMessage}")
            }
        }
    }
}
