package com.example.myciclo.repository

import com.example.myciclo.data.model.FotoEva
import com.example.myciclo.data.model.FotoEvaDao
import java.io.File

class EvaRepositorio(private val dao: FotoEvaDao) {
    suspend fun obtenerFotos(): List<FotoEva> = dao.obtenerFotos()
    suspend fun insertar(foto: FotoEva) = dao.insertar(foto)
    suspend fun actualizar(foto: FotoEva) = dao.actualizar(foto)

    suspend fun eliminar(foto: FotoEva) {
        dao.eliminar(foto)
        File(foto.ruta).delete()
    }
}
