package com.example.myciclo

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myciclo.data.model.ImagenS3
import com.example.myciclo.repository.ImagenRepositorio
import com.example.myciclo.view.ImagenesScreen
import com.example.myciclo.viewmodel.ImagenesViewModel
import org.junit.Rule
import org.junit.Test

/** @author Vicente Sandoval */
class RepositorioFalso(private val imagenes: List<ImagenS3>) : ImagenRepositorio() {
    override suspend fun obtenerImagenes(): List<ImagenS3> = imagenes
}

/** @author Vicente Sandoval */
class ImagenesScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val fakeImagenes = listOf(
        ImagenS3("patron1.png", "https://ejemplo.com/patron1.png"),
        ImagenS3("patron2.png", "https://ejemplo.com/patron2.png")
    )

    @Test
    fun los_nombres_de_las_imagenes_deben_aparecer_en_pantalla() {
        composeRule.setContent {
            ImagenesScreen(viewModel = ImagenesViewModel(RepositorioFalso(fakeImagenes)))
        }

        composeRule.onNodeWithText("Imágenes del bucket (2)").assertIsDisplayed()
        composeRule.onNodeWithText("patron1.png").assertIsDisplayed()
        composeRule.onNodeWithText("patron2.png").assertIsDisplayed()
    }

    @Test
    fun al_tocar_una_imagen_debe_abrirse_ampliada() {
        composeRule.setContent {
            ImagenesScreen(viewModel = ImagenesViewModel(RepositorioFalso(fakeImagenes)))
        }

        composeRule.onNodeWithText("patron1.png").performClick()

        composeRule.onNodeWithContentDescription("Cerrar").assertIsDisplayed()
    }
}
