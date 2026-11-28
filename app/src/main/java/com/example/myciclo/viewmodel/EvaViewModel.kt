package com.example.myciclo.viewmodel

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myciclo.data.model.FotoEva
import com.example.myciclo.data.model.PatronEva
import com.example.myciclo.repository.EvaRepositorio
import com.example.myciclo.repository.ConfiguracionRepositorio
import com.example.myciclo.repository.NubeRepositorio
import com.example.myciclo.repository.ServidorNoConfiguradoException
import com.example.myciclo.utils.comprimirFoto
import com.example.myciclo.utils.copiarDesdeGaleria
import com.example.myciclo.utils.moverAFotosEva
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.File
import java.io.IOException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class EvaUiState(
    val fotos: List<FotoEva> = emptyList(),
    val avisoVisto: Boolean = false,
    val procesando: Boolean = false,
    val fotoPendiente: File? = null,
    val vistaPrevia: ImageBitmap? = null,
    val patronPendiente: PatronEva? = null,
    val sincronizando: Boolean = false,
    val mensaje: String? = null
)

class EvaViewModel(
    private val repositorio: EvaRepositorio,
    private val configuracionRepositorio: ConfiguracionRepositorio,
    context: Context,
    private val nubeRepositorio: NubeRepositorio = NubeRepositorio(context)
) : ViewModel() {

    private val appContext = context.applicationContext

    private val _uiState = MutableStateFlow(EvaUiState())
    val uiState: StateFlow<EvaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val fotos = repositorio.obtenerFotos()
            val avisoVisto = configuracionRepositorio.obtenerConfiguracion().avisoEvaVisto
            _uiState.update { it.copy(fotos = fotos, avisoVisto = avisoVisto) }
        }
    }

    fun marcarAvisoVisto() {
        _uiState.update { it.copy(avisoVisto = true) }
        viewModelScope.launch {
            val configuracion = configuracionRepositorio.obtenerConfiguracion()
            configuracionRepositorio.guardarConfiguracion(configuracion.copy(avisoEvaVisto = true))
        }
    }

    fun procesarCaptura(original: File) {
        _uiState.update { it.copy(procesando = true) }
        viewModelScope.launch {
            val resultado = withContext(Dispatchers.IO) {
                val comprimida = comprimirFoto(appContext, original)
                original.delete()
                comprimida?.let { it to BitmapFactory.decodeFile(it.absolutePath)?.asImageBitmap() }
            }
            _uiState.update {
                if (resultado?.second == null) {
                    it.copy(procesando = false, mensaje = "No se pudo procesar la foto, intenta nuevamente")
                } else {
                    it.copy(procesando = false, fotoPendiente = resultado.first, vistaPrevia = resultado.second)
                }
            }
        }
    }

    fun procesarGaleria(uri: Uri) {
        _uiState.update { it.copy(procesando = true) }
        viewModelScope.launch {
            val copia = withContext(Dispatchers.IO) { copiarDesdeGaleria(appContext, uri) }
            if (copia == null) {
                _uiState.update { it.copy(procesando = false, mensaje = "No se pudo leer la imagen elegida") }
            } else {
                procesarCaptura(copia)
            }
        }
    }

    fun descartarFoto() {
        _uiState.value.fotoPendiente?.delete()
        _uiState.update { it.copy(fotoPendiente = null, vistaPrevia = null, patronPendiente = null) }
    }

    fun seleccionarPatronPendiente(patron: PatronEva) {
        _uiState.update { it.copy(patronPendiente = if (it.patronPendiente == patron) null else patron) }
    }

    fun guardarFoto() {
        val pendiente = _uiState.value.fotoPendiente ?: return
        val patron = _uiState.value.patronPendiente
        _uiState.update { it.copy(procesando = true) }
        viewModelScope.launch {
            val nombre = "eva_${LocalDateTime.now().format(FORMATO_NOMBRE)}.jpg"
            val destino = withContext(Dispatchers.IO) { moverAFotosEva(appContext, pendiente, nombre) }
            repositorio.insertar(
                FotoEva(
                    fecha = LocalDate.now().toString(),
                    ruta = destino.absolutePath,
                    creadoEn = System.currentTimeMillis(),
                    patron = patron?.name
                )
            )
            val fotos = repositorio.obtenerFotos()
            _uiState.update {
                it.copy(
                    fotos = fotos,
                    procesando = false,
                    fotoPendiente = null,
                    vistaPrevia = null,
                    patronPendiente = null,
                    mensaje = "Foto guardada en tu celular"
                )
            }
        }
    }

    fun actualizarPatron(foto: FotoEva, patron: PatronEva?) {
        viewModelScope.launch {
            repositorio.actualizar(foto.copy(patron = patron?.name))
            _uiState.update { it.copy(fotos = repositorio.obtenerFotos()) }
        }
    }

    fun eliminarFoto(foto: FotoEva) {
        viewModelScope.launch {
            repositorio.eliminar(foto)
            _uiState.update { it.copy(fotos = repositorio.obtenerFotos(), mensaje = "Foto eliminada") }
        }
    }

    /** @author Vicente Sandoval */
    fun subirANube(foto: FotoEva) {
        if (_uiState.value.sincronizando) return
        _uiState.update { it.copy(sincronizando = true) }
        viewModelScope.launch {
            val mensaje = try {
                val imagen = nubeRepositorio.subir(File(foto.ruta))
                repositorio.actualizar(foto.copy(idNube = imagen.id))
                "Foto subida a la nube"
            } catch (e: Exception) {
                "No se pudo subir: ${explicarError(e)}"
            }
            _uiState.update { it.copy(fotos = repositorio.obtenerFotos(), sincronizando = false, mensaje = mensaje) }
        }
    }

    /** @author Vicente Sandoval */
    fun quitarDeNube(foto: FotoEva) {
        val idNube = foto.idNube ?: return
        if (_uiState.value.sincronizando) return
        _uiState.update { it.copy(sincronizando = true) }
        viewModelScope.launch {
            val mensaje = try {
                val borrada = nubeRepositorio.eliminar(idNube)
                repositorio.actualizar(foto.copy(idNube = null))
                if (borrada) "Foto eliminada de la nube" else "La foto ya no estaba en la nube"
            } catch (e: Exception) {
                "No se pudo quitar de la nube: ${explicarError(e)}"
            }
            _uiState.update { it.copy(fotos = repositorio.obtenerFotos(), sincronizando = false, mensaje = mensaje) }
        }
    }

    /** @author Vicente Sandoval */
    private fun explicarError(e: Exception): String = when (e) {
        is ServidorNoConfiguradoException -> "falta configurar la IP del servidor"
        is HttpException -> "el servidor respondió error ${e.code()}"
        is IOException -> "el servidor no responde"
        else -> e.localizedMessage ?: "Error desconocido"
    }

    fun mostrarMensaje(texto: String) {
        _uiState.update { it.copy(mensaje = texto) }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }

    private companion object {
        val FORMATO_NOMBRE: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
    }
}
