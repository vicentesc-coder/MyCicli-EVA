package com.example.myciclo.data.model

import androidx.room.*

@Dao
interface FotoEvaDao {

    @Query("SELECT * FROM fotos_eva ORDER BY creadoEn DESC")
    suspend fun obtenerFotos(): List<FotoEva>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(foto: FotoEva)

    @Update
    suspend fun actualizar(foto: FotoEva)

    @Delete
    suspend fun eliminar(foto: FotoEva)
}
