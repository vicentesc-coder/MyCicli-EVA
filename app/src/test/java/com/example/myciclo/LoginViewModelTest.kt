package com.example.myciclo

import com.example.myciclo.viewmodel.LoginViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

/** @author Vicente Sandoval */
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest : StringSpec({

    val dispatcher = UnconfinedTestDispatcher()
    beforeTest { Dispatchers.setMain(dispatcher) }
    afterTest { Dispatchers.resetMain() }

    "iniciarSesion debe cargar y luego marcar el login como exitoso" {
        val viewModel = LoginViewModel()

        viewModel.iniciarSesion()
        viewModel.isLoading.value shouldBe true

        dispatcher.scheduler.advanceUntilIdle()
        viewModel.isLoading.value shouldBe false
        viewModel.loginExitoso.value shouldBe true
    }

    "resetLoginState debe volver el login a falso" {
        val viewModel = LoginViewModel()
        viewModel.iniciarSesion()
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.resetLoginState()

        viewModel.loginExitoso.value shouldBe false
    }
})
