package com.example.myciclo

import android.graphics.BitmapFactory
import android.net.Uri
import com.example.myciclo.data.model.Configuracion
import com.example.myciclo.data.model.FotoEva
import com.example.myciclo.data.model.ImagenNube
import com.example.myciclo.data.model.PatronEva
import com.example.myciclo.repository.ConfiguracionRepositorio
import com.example.myciclo.repository.EvaRepositorio
import com.example.myciclo.repository.NubeRepositorio
import com.example.myciclo.repository.ServidorNoConfiguradoException
import com.example.myciclo.utils.comprimirFoto
import com.example.myciclo.utils.copiarDesdeGaleria
import com.example.myciclo.utils.moverAFotosEva
import com.example.myciclo.viewmodel.EvaViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.File
import java.io.IOException

/** @author Vicente Sandoval */
@OptIn(ExperimentalCoroutinesApi::class)
class EvaViewModelTest : StringSpec({

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkStatic("com.example.myciclo.utils.ImagenUtilsKt")
        mockkStatic(BitmapFactory::class)
    }
    afterTest {
        Dispatchers.resetMain()
        unmockkAll()
    }

    val foto = FotoEva(id = 1, fecha = "2026-11-28", ruta = "eva_1.jpg", creadoEn = 0L)

    fun crearViewModel(
        repo: EvaRepositorio = mockk(relaxed = true),
        configuracion: ConfiguracionRepositorio = mockk(relaxed = true),
        nube: NubeRepositorio = mockk()
    ) = EvaViewModel(repo, configuracion, mockk(relaxed = true), nube)

    "al crearse debe cargar las fotos y si el aviso ya se vio" {
        val repo = mockk<EvaRepositorio>()
        coEvery { repo.obtenerFotos() } returns listOf(foto)
        val configuracion = mockk<ConfiguracionRepositorio>()
        coEvery { configuracion.obtenerConfiguracion() } returns Configuracion(avisoEvaVisto = true)

        val viewModel = crearViewModel(repo, configuracion)

        viewModel.uiState.value.fotos shouldContainExactly listOf(foto)
        viewModel.uiState.value.avisoVisto shouldBe true
    }

    "marcarAvisoVisto debe guardarlo en la configuración" {
        val configuracion = mockk<ConfiguracionRepositorio>(relaxed = true)
        coEvery { configuracion.obtenerConfiguracion() } returns Configuracion()
        val viewModel = crearViewModel(configuracion = configuracion)

        viewModel.marcarAvisoVisto()

        viewModel.uiState.value.avisoVisto shouldBe true
        coVerify { configuracion.guardarConfiguracion(Configuracion(avisoEvaVisto = true)) }
    }

    "seleccionarPatronPendiente debe marcar el patrón y desmarcarlo al tocarlo de nuevo" {
        val viewModel = crearViewModel()

        viewModel.seleccionarPatronPendiente(PatronEva.HELECHO)
        viewModel.uiState.value.patronPendiente shouldBe PatronEva.HELECHO

        viewModel.seleccionarPatronPendiente(PatronEva.HELECHO)
        viewModel.uiState.value.patronPendiente shouldBe null
    }

    "procesarCaptura debe avisar si la foto no se pudo procesar" {
        every { comprimirFoto(any(), any()) } returns null
        val viewModel = crearViewModel()

        viewModel.procesarCaptura(File("captura.jpg"))

        withTimeout(3000) { viewModel.uiState.first { it.mensaje != null } }
        viewModel.uiState.value.mensaje shouldBe "No se pudo procesar la foto, intenta nuevamente"
        viewModel.uiState.value.procesando shouldBe false
    }

    "procesarGaleria debe avisar si la imagen no se pudo leer" {
        every { copiarDesdeGaleria(any(), any()) } returns null
        val viewModel = crearViewModel()

        viewModel.procesarGaleria(mockk<Uri>())

        withTimeout(3000) { viewModel.uiState.first { it.mensaje != null } }
        viewModel.uiState.value.mensaje shouldBe "No se pudo leer la imagen elegida"
    }

    "una foto de la galería debe quedar pendiente y guardarse con su patrón" {
        every { copiarDesdeGaleria(any(), any()) } returns File("copia.jpg")
        every { comprimirFoto(any(), any()) } returns File("comprimida.jpg")
        every { BitmapFactory.decodeFile(any()) } returns mockk(relaxed = true)
        every { moverAFotosEva(any(), any(), any()) } returns File("eva_guardada.jpg")
        val repo = mockk<EvaRepositorio>(relaxed = true)
        val viewModel = crearViewModel(repo)

        viewModel.procesarGaleria(mockk<Uri>())
        withTimeout(3000) { viewModel.uiState.first { it.fotoPendiente != null } }
        viewModel.uiState.value.vistaPrevia shouldNotBe null

        viewModel.seleccionarPatronPendiente(PatronEva.PARCIAL)
        viewModel.guardarFoto()
        withTimeout(3000) { viewModel.uiState.first { it.mensaje != null } }

        viewModel.uiState.value.mensaje shouldBe "Foto guardada en tu celular"
        viewModel.uiState.value.fotoPendiente shouldBe null
        coVerify { repo.insertar(match { it.patron == "PARCIAL" && it.ruta.endsWith("eva_guardada.jpg") }) }
    }

    "descartarFoto debe borrar la foto pendiente" {
        every { comprimirFoto(any(), any()) } returns File("comprimida.jpg")
        every { BitmapFactory.decodeFile(any()) } returns mockk(relaxed = true)
        val viewModel = crearViewModel()
        viewModel.procesarCaptura(File("captura.jpg"))
        withTimeout(3000) { viewModel.uiState.first { it.fotoPendiente != null } }

        viewModel.descartarFoto()

        viewModel.uiState.value.fotoPendiente shouldBe null
        viewModel.uiState.value.vistaPrevia shouldBe null
    }

    "actualizarPatron y eliminarFoto deben usar el repositorio" {
        val repo = mockk<EvaRepositorio>(relaxed = true)
        val viewModel = crearViewModel(repo)

        viewModel.actualizarPatron(foto, PatronEva.HELECHO)
        viewModel.eliminarFoto(foto)

        coVerify { repo.actualizar(foto.copy(patron = "HELECHO")) }
        coVerify { repo.eliminar(foto) }
        viewModel.uiState.value.mensaje shouldBe "Foto eliminada"
    }

    "mostrarMensaje y mensajeMostrado deben poner y quitar el mensaje" {
        val viewModel = crearViewModel()

        viewModel.mostrarMensaje("Hola")
        viewModel.uiState.value.mensaje shouldBe "Hola"

        viewModel.mensajeMostrado()
        viewModel.uiState.value.mensaje shouldBe null
    }

    "subirANube debe guardar el id de la nube y avisar que se subió" {
        val repo = mockk<EvaRepositorio>(relaxed = true)
        val nube = mockk<NubeRepositorio>()
        coEvery { nube.subir(any()) } returns ImagenNube(7, "eva-7.jpg", "https://bucket/eva-7.jpg")
        val viewModel = crearViewModel(repo, nube = nube)

        viewModel.subirANube(foto)

        coVerify { repo.actualizar(foto.copy(idNube = 7)) }
        viewModel.uiState.value.mensaje shouldBe "Foto subida a la nube"
        viewModel.uiState.value.sincronizando shouldBe false
    }

    "subirANube debe avisar si no se configuró el servidor" {
        val repo = mockk<EvaRepositorio>(relaxed = true)
        val nube = mockk<NubeRepositorio>()
        coEvery { nube.subir(any()) } throws ServidorNoConfiguradoException()
        val viewModel = crearViewModel(repo, nube = nube)

        viewModel.subirANube(foto)

        viewModel.uiState.value.mensaje shouldBe "No se pudo subir: falta configurar la IP del servidor"
        coVerify(exactly = 0) { repo.actualizar(any()) }
    }

    "subirANube debe avisar si el servidor no responde" {
        val nube = mockk<NubeRepositorio>()
        coEvery { nube.subir(any()) } throws IOException("timeout")
        val viewModel = crearViewModel(nube = nube)

        viewModel.subirANube(foto)

        viewModel.uiState.value.mensaje shouldBe "No se pudo subir: el servidor no responde"
    }

    "subirANube debe mostrar el código si el servidor responde con error" {
        val nube = mockk<NubeRepositorio>()
        val error = Response.error<Any>(502, "".toResponseBody())
        coEvery { nube.subir(any()) } throws HttpException(error)
        val viewModel = crearViewModel(nube = nube)

        viewModel.subirANube(foto)

        viewModel.uiState.value.mensaje shouldBe "No se pudo subir: el servidor respondió error 502"
    }

    "quitarDeNube debe borrar el id de la nube y avisar que se eliminó" {
        val repo = mockk<EvaRepositorio>(relaxed = true)
        val nube = mockk<NubeRepositorio>()
        coEvery { nube.eliminar(7) } returns true
        val viewModel = crearViewModel(repo, nube = nube)

        viewModel.quitarDeNube(foto.copy(idNube = 7))

        coVerify { repo.actualizar(foto) }
        viewModel.uiState.value.mensaje shouldBe "Foto eliminada de la nube"
    }

    "quitarDeNube debe avisar si la foto ya no estaba en la nube" {
        val nube = mockk<NubeRepositorio>()
        coEvery { nube.eliminar(7) } returns false
        val viewModel = crearViewModel(nube = nube)

        viewModel.quitarDeNube(foto.copy(idNube = 7))

        viewModel.uiState.value.mensaje shouldBe "La foto ya no estaba en la nube"
    }

    "quitarDeNube debe avisar si falla y no tocar una foto que no está en la nube" {
        val repo = mockk<EvaRepositorio>(relaxed = true)
        val nube = mockk<NubeRepositorio>()
        coEvery { nube.eliminar(7) } throws RuntimeException("sin permiso")
        val viewModel = crearViewModel(repo, nube = nube)

        viewModel.quitarDeNube(foto)
        viewModel.uiState.value.mensaje shouldBe null

        viewModel.quitarDeNube(foto.copy(idNube = 7))
        viewModel.uiState.value.mensaje shouldBe "No se pudo quitar de la nube: sin permiso"
        coVerify(exactly = 0) { repo.actualizar(any()) }
    }
})
