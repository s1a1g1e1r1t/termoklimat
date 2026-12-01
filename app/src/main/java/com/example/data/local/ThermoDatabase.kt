package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TemperatureReadingEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ThermoDatabase : RoomDatabase() {
    abstract fun temperatureReadingDao(): TemperatureReadingDao

    companion object {
        @Volatile
        private var INSTANCE: ThermoDatabase? = null

        fun getInstance(context: Context): ThermoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ThermoDatabase::class.java,
                    "thermo_klimat_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
