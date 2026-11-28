package com.example.myciclo.data.remote

import android.content.Context
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** @author Vicente Sandoval */
object MicroservicioInstance {
    const val PUERTO = 8080
    private const val PREFERENCIAS = "microservicio"
    private const val CLAVE_DIRECCION = "direccion"

    private var urlActual: String? = null
    private var apiActual: MicroservicioApi? = null

    fun direccionGuardada(context: Context): String? =
        context.getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE).getString(CLAVE_DIRECCION, null)

    fun guardarDireccion(context: Context, texto: String): String {
        val url = normalizarDireccion(texto)
        context.getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE)
            .edit()
            .putString(CLAVE_DIRECCION, url)
            .apply()
        return url
    }

    fun normalizarDireccion(texto: String): String {
        var url = texto.trim().removeSuffix("/")
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "http://$url"
        }
        if (!url.substringAfter("://").contains(":")) {
            url = "$url:$PUERTO"
        }
        return "$url/"
    }

    fun api(context: Context): MicroservicioApi? = direccionGuardada(context)?.let { api(it) }

    @Synchronized
    fun api(url: String): MicroservicioApi {
        if (url != urlActual || apiActual == null) {
            apiActual = Retrofit.Builder()
                .baseUrl(url)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(MicroservicioApi::class.java)
            urlActual = url
        }
        return apiActual!!
    }
}
