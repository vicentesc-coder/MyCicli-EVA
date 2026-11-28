package com.example.myciclo

import com.example.myciclo.data.remote.MicroservicioInstance
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

/** @author Vicente Sandoval */
class MicroservicioInstanceTest : StringSpec({

    "una IP sola debe quedar con http y el puerto 8080" {
        MicroservicioInstance.normalizarDireccion("54.210.10.5") shouldBe "http://54.210.10.5:8080/"
    }

    "debe respetar el puerto y el esquema que se escriban" {
        MicroservicioInstance.normalizarDireccion(" http://54.210.10.5:9000/ ") shouldBe "http://54.210.10.5:9000/"
        MicroservicioInstance.normalizarDireccion("https://mi-servidor.com") shouldBe "https://mi-servidor.com:8080/"
    }
})
