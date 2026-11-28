package com.example.myciclo.repository

import android.content.Context
import com.example.myciclo.data.model.ImagenNube
import com.example.myciclo.data.remote.MicroservicioApi
import com.example.myciclo.data.remote.MicroservicioInstance
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.HttpException
import java.io.File

/** @author Vicente Sandoval */
class ServidorNoConfiguradoException : Exception("Falta configurar la IP del servidor")

/** @author Vicente Sandoval */
open class NubeRepositorio(private val obtenerApi: () -> MicroservicioApi?) {

    constructor(context: Context) : this({ MicroservicioInstance.api(context.applicationContext) })

    open suspend fun subir(archivo: File): ImagenNube {
        val parte = MultipartBody.Part.createFormData(
            "archivo",
            archivo.name,
            archivo.asRequestBody("image/jpeg".toMediaType())
        )
        return api().subir(parte)
    }

    open suspend fun eliminar(id: Long): Boolean {
        val respuesta = api().eliminar(id)
        return when {
            respuesta.isSuccessful -> true
            respuesta.code() == 404 -> false
            else -> throw HttpException(respuesta)
        }
    }

    private fun api(): MicroservicioApi = obtenerApi() ?: throw ServidorNoConfiguradoException()
}
