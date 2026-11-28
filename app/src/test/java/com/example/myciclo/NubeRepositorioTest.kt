package com.example.myciclo

import com.example.myciclo.data.model.ImagenNube
import com.example.myciclo.data.remote.MicroservicioApi
import com.example.myciclo.repository.NubeRepositorio
import com.example.myciclo.repository.ServidorNoConfiguradoException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.File

/** @author Vicente Sandoval */
class NubeRepositorioTest : StringSpec({

    "subir debe enviar la foto y devolver lo que responde el microservicio" {
        val api = mockk<MicroservicioApi>()
        val respuesta = ImagenNube(1, "eva-1.jpg", "https://bucket/eva-1.jpg")
        coEvery { api.subir(any()) } returns respuesta
        val foto = File.createTempFile("eva", ".jpg").apply { writeBytes(byteArrayOf(1, 2, 3)) }

        NubeRepositorio { api }.subir(foto) shouldBe respuesta

        foto.delete()
    }

    "eliminar debe distinguir entre borrada, inexistente y error" {
        val api = mockk<MicroservicioApi>()
        coEvery { api.eliminar(1) } returns Response.success(204, Unit)
        coEvery { api.eliminar(2) } returns Response.error(404, "".toResponseBody())
        coEvery { api.eliminar(3) } returns Response.error(500, "".toResponseBody())
        val repositorio = NubeRepositorio { api }

        repositorio.eliminar(1) shouldBe true
        repositorio.eliminar(2) shouldBe false
        shouldThrow<HttpException> { repositorio.eliminar(3) }
    }

    "sin IP configurada debe avisar que falta el servidor" {
        shouldThrow<ServidorNoConfiguradoException> { NubeRepositorio { null }.eliminar(1) }
    }
})
