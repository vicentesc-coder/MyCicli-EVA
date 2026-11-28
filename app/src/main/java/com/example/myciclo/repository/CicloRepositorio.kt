package com.example.myciclo.repository

import com.example.myciclo.data.model.Ciclo
import com.example.myciclo.data.model.CicloDao

class CicloRepositorio(private val dao: CicloDao) {
    suspend fun obtenerUltimoCiclo(): Ciclo? = dao.obtenerUltimoCiclo()
    suspend fun obtenerTodos(): List<Ciclo> = dao.obtenerTodos()
    suspend fun insertar(ciclo: Ciclo) = dao.insertar(ciclo)
}
