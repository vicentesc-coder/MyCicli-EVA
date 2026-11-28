package com.example.myciclo.data.model

import androidx.room.*

@Dao
interface CicloDao {

    @Query("SELECT * FROM ciclos ORDER BY id DESC LIMIT 1")
    suspend fun obtenerUltimoCiclo(): Ciclo?

    @Query("SELECT * FROM ciclos ORDER BY id DESC")
    suspend fun obtenerTodos(): List<Ciclo>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(ciclo: Ciclo)
}
