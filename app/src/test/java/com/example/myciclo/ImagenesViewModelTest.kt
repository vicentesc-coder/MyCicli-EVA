package com.example.myciclo

import com.example.myciclo.data.model.ImagenS3
import com.example.myciclo.repository.ImagenRepositorio
import com.example.myciclo.viewmodel.ImagenesViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

/** @author Vicente Sandoval */
@OptIn(ExperimentalCoroutinesApi::class)
class ImagenesViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "uiState debe contener las imágenes que entrega el repositorio" {
        val fakeImagenes = listOf(
            ImagenS3("patron1.png", "https://ejemplo.com/patron1.png"),
            ImagenS3("patron2.png", "https://ejemplo.com/patron2.png")
        )
        val repo = mockk<ImagenRepositorio>()
        coEvery { repo.obtenerImagenes() } returns fakeImagenes

        val viewModel = ImagenesViewModel(repo)

        viewModel.uiState.value.cargando shouldBe false
        viewModel.uiState.value.imagenes shouldContainExactly fakeImagenes
    }

    "uiState debe mostrar un error si la consulta falla" {
        val repo = mockk<ImagenRepositorio>()
        coEvery { repo.obtenerImagenes() } throws RuntimeException("sin internet")

        val viewModel = ImagenesViewModel(repo)

        viewModel.uiState.value.imagenes.shouldBeEmpty()
        viewModel.uiState.value.error!! shouldContain "sin internet"
    }
})
