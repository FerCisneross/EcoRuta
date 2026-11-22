package com.example.ecoruta.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [EstacionEntity::class, RutaHabitualEntity::class, ReporteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class EcoRutaDatabase : RoomDatabase() {
    abstract fun estacionDao(): EstacionDao
    abstract fun rutaDao(): RutaDao
    abstract fun reporteDao(): ReporteDao

    companion object {
        @Volatile
        private var INSTANCE: EcoRutaDatabase? = null

        fun getInstance(context: Context): EcoRutaDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    EcoRutaDatabase::class.java,
                    "ecoruta_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}