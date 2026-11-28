package com.example.myciclo.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

private const val LADO_MAXIMO = 1280
private const val CALIDAD_JPEG = 80

private const val CARPETA_CAPTURAS = "capturas"
private const val CARPETA_EVA = "eva"

fun crearArchivoCaptura(context: Context): File {
    val carpeta = File(context.cacheDir, CARPETA_CAPTURAS).apply { mkdirs() }
    return File(carpeta, "captura_${System.currentTimeMillis()}.jpg")
}

fun copiarDesdeGaleria(context: Context, uri: Uri): File? {
    return try {
        val destino = crearArchivoCaptura(context)
        context.contentResolver.openInputStream(uri)?.use { entrada ->
            FileOutputStream(destino).use { salida -> entrada.copyTo(salida) }
        } ?: return null
        destino
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun uriParaCamara(context: Context, archivo: File): Uri =
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)

fun comprimirFoto(context: Context, original: File): File? {
    return try {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(original.absolutePath, limites)
        if (limites.outWidth <= 0 || limites.outHeight <= 0) return null

        var muestreo = 1
        while (maxOf(limites.outWidth, limites.outHeight) / (muestreo * 2) >= LADO_MAXIMO) {
            muestreo *= 2
        }
        val decodificado = BitmapFactory.decodeFile(
            original.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = muestreo }
        ) ?: return null

        val escala = minOf(1f, LADO_MAXIMO.toFloat() / maxOf(decodificado.width, decodificado.height))
        val matriz = Matrix().apply {
            postScale(escala, escala)
            postRotate(gradosRotacion(original).toFloat())
        }
        val final = Bitmap.createBitmap(
            decodificado, 0, 0, decodificado.width, decodificado.height, matriz, true
        )
        if (final !== decodificado) decodificado.recycle()

        val salida = File(original.parentFile, "comprimida_${System.currentTimeMillis()}.jpg")
        FileOutputStream(salida).use { out ->
            final.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPEG, out)
        }
        final.recycle()
        salida
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun moverAFotosEva(context: Context, comprimida: File, nombre: String): File {
    val carpeta = File(context.filesDir, CARPETA_EVA).apply { mkdirs() }
    val destino = File(carpeta, nombre)

    comprimida.copyTo(destino, overwrite = true)
    comprimida.delete()
    return destino
}

fun cargarMiniatura(ruta: String, ladoObjetivo: Int): Bitmap? {
    val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(ruta, limites)
    if (limites.outWidth <= 0) return null
    var muestreo = 1
    while (minOf(limites.outWidth, limites.outHeight) / (muestreo * 2) >= ladoObjetivo) {
        muestreo *= 2
    }
    return BitmapFactory.decodeFile(ruta, BitmapFactory.Options().apply { inSampleSize = muestreo })
}

private fun gradosRotacion(archivo: File): Int =
    when (ExifInterface(archivo.absolutePath)
        .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90
        ExifInterface.ORIENTATION_ROTATE_180 -> 180
        ExifInterface.ORIENTATION_ROTATE_270 -> 270
        else -> 0
    }
