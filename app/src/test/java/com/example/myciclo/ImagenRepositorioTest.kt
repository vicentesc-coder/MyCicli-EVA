package com.example.myciclo

import com.example.myciclo.data.model.ImagenS3
import com.example.myciclo.data.remote.S3ApiService
import com.example.myciclo.data.remote.S3Instance
import com.example.myciclo.repository.ImagenRepositorio
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody

/** @author Vicente Sandoval */
class ImagenRepositorioTest : StringSpec({

    "obtenerImagenes() debe devolver solo las imágenes del bucket con su URL" {
        val xmlDeS3 = """
            <ListBucketResult>
                <Contents><Key>patron 1.png</Key></Contents>
                <Contents><Key>notas.txt</Key></Contents>
                <Contents><Key>eva/patron2.jpg</Key></Contents>
            </ListBucketResult>
        """.trimIndent()

        val mockApi = mockk<S3ApiService>()
        coEvery { mockApi.listarObjetos(any()) } returns xmlDeS3.toResponseBody()

        val repo = ImagenRepositorio(mockApi)

        runTest {
            repo.obtenerImagenes() shouldContainExactly listOf(
                ImagenS3("patron 1.png", S3Instance.URL_BUCKET + "patron%201.png"),
                ImagenS3("patron2.jpg", S3Instance.URL_BUCKET + "eva/patron2.jpg")
            )
        }
    }
})
