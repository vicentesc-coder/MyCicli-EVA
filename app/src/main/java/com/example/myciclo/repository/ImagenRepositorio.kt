package com.example.myciclo.repository

import com.example.myciclo.data.model.ImagenS3
import com.example.myciclo.data.remote.S3ApiService
import com.example.myciclo.data.remote.S3Instance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URLEncoder

/** @author Vicente Sandoval */
open class ImagenRepositorio(private val api: S3ApiService = S3Instance.api) {
    private val extensiones = listOf(".jpg", ".jpeg", ".png", ".webp", ".gif")

    open suspend fun obtenerImagenes(): List<ImagenS3> = withContext(Dispatchers.IO) {
        val xml = api.listarObjetos().string()
        leerClaves(xml)
            .filter { clave -> extensiones.any { clave.lowercase().endsWith(it) } }
            .map { clave ->
                ImagenS3(
                    nombre = clave.substringAfterLast("/"),
                    url = S3Instance.URL_BUCKET + codificarRuta(clave)
                )
            }
    }

    private fun leerClaves(xml: String): List<String> =
        Regex("<Key>(.*?)</Key>").findAll(xml)
            .map { it.groupValues[1].replace("&amp;", "&") }
            .toList()

    private fun codificarRuta(clave: String): String =
        clave.split("/").joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
}
