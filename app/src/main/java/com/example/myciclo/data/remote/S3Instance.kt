package com.example.myciclo.data.remote

import retrofit2.Retrofit

/** @author Vicente Sandoval */
object S3Instance {
    const val NOMBRE_BUCKET = "mi-app-img-produccion-myciclo"
    const val REGION = "us-east-1"
    const val URL_BUCKET = "https://$NOMBRE_BUCKET.s3.$REGION.amazonaws.com/"

    val api: S3ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BUCKET)
            .build()
            .create(S3ApiService::class.java)
    }
}
