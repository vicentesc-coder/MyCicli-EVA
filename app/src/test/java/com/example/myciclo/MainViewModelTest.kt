package com.example.myciclo

import androidx.lifecycle.SavedStateHandle
import com.example.myciclo.viewmodel.MainViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

/** @author Vicente Sandoval */
class MainViewModelTest : StringSpec({

    "debe partir en la primera pestaña con los ajustes cerrados" {
        val viewModel = MainViewModel(SavedStateHandle())

        viewModel.itemSeleccionado.value shouldBe 0
        viewModel.mostrarAjustes.value shouldBe false
    }

    "debe recordar la pestaña guardada" {
        val viewModel = MainViewModel(SavedStateHandle(mapOf("item_seleccionado" to 2)))

        viewModel.itemSeleccionado.value shouldBe 2
    }

    "abrir y cerrar los ajustes debe cambiar mostrarAjustes" {
        val viewModel = MainViewModel(SavedStateHandle())

        viewModel.abrirAjustes()
        viewModel.mostrarAjustes.value shouldBe true

        viewModel.cerrarAjustes()
        viewModel.mostrarAjustes.value shouldBe false
    }

    "seleccionarItem debe cambiar la pestaña, guardarla y cerrar los ajustes" {
        val estadoGuardado = SavedStateHandle()
        val viewModel = MainViewModel(estadoGuardado)
        viewModel.abrirAjustes()

        viewModel.seleccionarItem(3)

        viewModel.itemSeleccionado.value shouldBe 3
        estadoGuardado.get<Int>("item_seleccionado") shouldBe 3
        viewModel.mostrarAjustes.value shouldBe false
    }
})
