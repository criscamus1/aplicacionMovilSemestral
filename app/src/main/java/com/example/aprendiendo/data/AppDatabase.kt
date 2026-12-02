package com.example.aprendiendo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Base de datos local (Room)
// Los usuarios ya no están aquí: el login se hace contra el backend (MySQL).
@Database(entities = [MaterialDescargado::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun descargaDao(): DescargaDao

    companion object {
        private var instancia: AppDatabase? = null

        fun obtener(context: Context): AppDatabase {
            if (instancia == null) {
                instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mpaz.db"
                )
                    .fallbackToDestructiveMigration(true)   // versión nueva: borra la tabla vieja de usuarios
                    .build()
            }
            return instancia!!
        }
    }
}
