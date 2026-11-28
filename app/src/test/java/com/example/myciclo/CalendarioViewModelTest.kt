package com.example.myciclo

import com.example.myciclo.data.model.Ciclo
import com.example.myciclo.data.model.FaseCiclo
import com.example.myciclo.repository.CicloRepositorio
import com.example.myciclo.viewmodel.CalendarioViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.time.LocalDate

/** @author Vicente Sandoval */
@OptIn(ExperimentalCoroutinesApi::class)
class CalendarioViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val ciclo = Ciclo(fechaInicio = "2026-11-11", duracionCiclo = 28, duracionPeriodo = 5)

    "al crearse debe cargar los ciclos y calcular la fase de cada fecha" {
        val repo = mockk<CicloRepositorio>()
        coEvery { repo.obtenerTodos() } returns listOf(ciclo)

        val viewModel = CalendarioViewModel(repo)

        viewModel.ciclos.value shouldContainExactly listOf(ciclo)
        viewModel.faseParaFecha(LocalDate.of(2026, 11, 11)) shouldBe FaseCiclo.MENSTRUAL
        viewModel.estadoParaFecha(LocalDate.of(2026, 11, 12))!!.diaCiclo shouldBe 2
    }

    "sin ciclos registrados ninguna fecha debe tener fase" {
        val repo = mockk<CicloRepositorio>()
        coEvery { repo.obtenerTodos() } returns emptyList()

        val viewModel = CalendarioViewModel(repo)

        viewModel.faseParaFecha(LocalDate.of(2026, 11, 11)) shouldBe null
    }

    "registrarInicioPeriodo debe guardar el ciclo y volver a cargar la lista" {
        val repo = mockk<CicloRepositorio>(relaxed = true)
        coEvery { repo.obtenerTodos() } returnsMany listOf(emptyList(), listOf(ciclo))

        val viewModel = CalendarioViewModel(repo)
        viewModel.registrarInicioPeriodo(LocalDate.of(2026, 11, 11), 28, 5)

        coVerify { repo.insertar(ciclo) }
        viewModel.ciclos.value shouldContainExactly listOf(ciclo)
    }
})
