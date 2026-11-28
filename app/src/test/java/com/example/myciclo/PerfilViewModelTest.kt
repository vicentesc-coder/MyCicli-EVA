package com.example.myciclo

import android.app.Application
import com.example.myciclo.data.MyCicloDbHelper
import com.example.myciclo.data.model.UsuarioPerfil
import com.example.myciclo.repository.PerfilRepositorio
import com.example.myciclo.viewmodel.PerfilViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkObject
import io.mockk.runs
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout

/** @author Vicente Sandoval */
class PerfilViewModelTest : StringSpec({

    beforeTest {
        mockkObject(MyCicloDbHelper.Companion)
        every { MyCicloDbHelper.obtener(any()) } returns mockk(relaxed = true)
        mockkConstructor(PerfilRepositorio::class)
        every { anyConstructed<PerfilRepositorio>().obtenerPerfil() } returns UsuarioPerfil(nombre = "Ana")
        every { anyConstructed<PerfilRepositorio>().guardarPerfil(any()) } just runs
    }
    afterTest { unmockkAll() }

    suspend fun crearViewModel(): PerfilViewModel {
        val viewModel = PerfilViewModel(mockk<Application>(relaxed = true))
        withTimeout(3000) { viewModel.cargado.first { it } }
        return viewModel
    }

    "al crearse debe cargar el perfil guardado" {
        val viewModel = crearViewModel()

        viewModel.perfil.value.nombre shouldBe "Ana"
    }

    "registrarUsuario debe guardar el perfil nuevo" {
        val viewModel = crearViewModel()

        viewModel.registrarUsuario("Bea", "Soto", "bea@correo.cl", "1234")

        withTimeout(3000) { viewModel.perfil.first { it.nombre == "Bea" } }
        verify { anyConstructed<PerfilRepositorio>().guardarPerfil(match { it.correo == "bea@correo.cl" && it.onboardingCompletado }) }
    }

    "guardarDatosPerfil debe guardar los datos del formulario" {
        val viewModel = crearViewModel()

        viewModel.guardarDatosPerfil("Bea", "Soto", "bea@correo.cl", "Planificar", "30", "", true)

        withTimeout(3000) { viewModel.perfil.first { it.objetivoPrincipal == "Planificar" } }
        viewModel.perfil.value.duracionPromedioCiclo shouldBe "30"
    }

    "cerrarSesion debe dejar el perfil vacío" {
        val viewModel = crearViewModel()

        viewModel.cerrarSesion()

        withTimeout(3000) { viewModel.perfil.first { it == UsuarioPerfil() } }
        verify { anyConstructed<PerfilRepositorio>().guardarPerfil(UsuarioPerfil()) }
    }
})
