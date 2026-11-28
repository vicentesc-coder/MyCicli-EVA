package com.example.myciclo

import com.example.myciclo.data.model.Configuracion
import com.example.myciclo.repository.ConfiguracionRepositorio
import com.example.myciclo.viewmodel.ConfiguracionViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

/** @author Vicente Sandoval */
@OptIn(ExperimentalCoroutinesApi::class)
class ConfiguracionViewModelTest : StringSpec({

    val dispatcher = UnconfinedTestDispatcher()
    beforeTest { Dispatchers.setMain(dispatcher) }
    afterTest { Dispatchers.resetMain() }

    val guardada = Configuracion(nombre = "Ana", apellido = "Pérez", correo = "ana@correo.cl", duracionCiclo = "28")

    fun crearRepositorio(): ConfiguracionRepositorio {
        val repo = mockk<ConfiguracionRepositorio>(relaxed = true)
        coEvery { repo.obtenerConfiguracion() } returns guardada
        return repo
    }

    "al crearse debe cargar los datos guardados" {
        val viewModel = ConfiguracionViewModel(crearRepositorio())

        viewModel.estado.value.nombre shouldBe "Ana"
        viewModel.estado.value.correo shouldBe "ana@correo.cl"
        viewModel.estado.value.duracionCiclo shouldBe "28"
    }

    "los cambios en los campos deben actualizar el estado" {
        val viewModel = ConfiguracionViewModel(crearRepositorio())

        viewModel.onNombreChange("Bea")
        viewModel.onApellidoChange("Soto")
        viewModel.onCorreoChange("bea@correo.cl")
        viewModel.onDuracionCicloChange("30")

        viewModel.estado.value.nombre shouldBe "Bea"
        viewModel.estado.value.apellido shouldBe "Soto"
        viewModel.estado.value.correo shouldBe "bea@correo.cl"
        viewModel.estado.value.duracionCiclo shouldBe "30"
    }

    "validarFormulario debe marcar los errores si los datos no son válidos" {
        val viewModel = ConfiguracionViewModel(crearRepositorio())

        viewModel.onNombreChange("")
        viewModel.onApellidoChange("")
        viewModel.onCorreoChange("correo-malo")
        viewModel.onDuracionCicloChange("10")

        viewModel.validarFormulario() shouldBe false
        viewModel.estado.value.errores.nombre shouldNotBe null
        viewModel.estado.value.errores.correo shouldBe "CORREO INVÁLIDO"
        viewModel.estado.value.errores.duracionCiclo shouldBe "DEBE SER UN NÚMERO ENTRE 21 Y 40"
    }

    "guardarConfiguracion debe guardar los datos y mostrar el mensaje" {
        val repo = crearRepositorio()
        val viewModel = ConfiguracionViewModel(repo)
        viewModel.onNombreChange("  Bea  ")

        viewModel.guardarConfiguracion()

        coVerify { repo.guardarConfiguracion(guardada.copy(nombre = "Bea")) }
        viewModel.mostrarMensaje.value shouldBe true
        dispatcher.scheduler.advanceUntilIdle()
        viewModel.mostrarMensaje.value shouldBe false
    }

    "guardarConfiguracion no debe guardar si el formulario tiene errores" {
        val repo = crearRepositorio()
        val viewModel = ConfiguracionViewModel(repo)
        viewModel.onCorreoChange("correo-malo")

        viewModel.guardarConfiguracion()

        coVerify(exactly = 0) { repo.guardarConfiguracion(any()) }
    }
})
