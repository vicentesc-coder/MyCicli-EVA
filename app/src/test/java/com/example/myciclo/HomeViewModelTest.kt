package com.example.myciclo

import com.example.myciclo.data.model.Ciclo
import com.example.myciclo.data.model.FaseCiclo
import com.example.myciclo.repository.CicloRepositorio
import com.example.myciclo.viewmodel.HomeUiState
import com.example.myciclo.viewmodel.HomeViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.time.LocalDate

/** @author Vicente Sandoval */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "antes de cargar el estado debe ser Cargando" {
        HomeViewModel(mockk()).uiState.value shouldBe HomeUiState.Cargando
    }

    "sin ciclo registrado el estado debe ser SinCiclo" {
        val repo = mockk<CicloRepositorio>()
        coEvery { repo.obtenerUltimoCiclo() } returns null

        val viewModel = HomeViewModel(repo)
        viewModel.cargar()

        viewModel.uiState.value shouldBe HomeUiState.SinCiclo
    }

    "con un período que empezó hoy debe mostrar la fase menstrual y una recomendación" {
        val repo = mockk<CicloRepositorio>()
        coEvery { repo.obtenerUltimoCiclo() } returns Ciclo(fechaInicio = LocalDate.now().toString())

        val viewModel = HomeViewModel(repo)
        viewModel.cargar()
        viewModel.cargar()

        val estado = viewModel.uiState.value.shouldBeInstanceOf<HomeUiState.ConCiclo>()
        estado.estado.fase shouldBe FaseCiclo.MENSTRUAL
        FaseCiclo.MENSTRUAL.recomendaciones shouldContain estado.recomendacion
    }
})
