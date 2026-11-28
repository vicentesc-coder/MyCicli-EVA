package com.example.myciclo.data.model

import androidx.room.*

@Dao
interface ConfiguracionDao {

    @Query("SELECT * FROM configuracion WHERE id = 1")
    suspend fun obtenerConfiguracion(): Configuracion?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(configuracion: Configuracion)
}
