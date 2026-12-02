package com.example.aprendiendo.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface DescargaDao {

    // Guarda (o reemplaza si ya estaba descargado)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(material: MaterialDescargado)

    @Query("SELECT * FROM descargas")
    suspend fun todas(): List<MaterialDescargado>

    @Query("DELETE FROM descargas WHERE id = :id")
    suspend fun borrar(id: Long)
}
