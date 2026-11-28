package com.example.myciclo.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query

/** @author Vicente Sandoval */
interface S3ApiService {
    @GET("/")
    suspend fun listarObjetos(@Query("list-type") tipoLista: Int = 2): ResponseBody
}
