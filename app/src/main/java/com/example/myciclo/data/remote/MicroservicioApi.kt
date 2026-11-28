package com.example.myciclo.data.remote

import com.example.myciclo.data.model.ImagenNube
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

/** @author Vicente Sandoval */
interface MicroservicioApi {
    @GET("api/imagenes")
    suspend fun listar(): ResponseBody

    @Multipart
    @POST("api/imagenes")
    suspend fun subir(@Part archivo: MultipartBody.Part): ImagenNube

    @DELETE("api/imagenes/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
