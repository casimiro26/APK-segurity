package com.example.seguridadsrrobot.data

import android.content.Context
import androidx.room.Room

object ServiceLocator {
    @Volatile private var dbInstance: AppDatabase? = null

    fun provideDatabase(context: Context): AppDatabase =
        dbInstance ?: synchronized(this) {
            dbInstance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "sr_robot_security.db"
            )
            .addMigrations(MIGRATION_1_2) // Agregar migración específica
            .fallbackToDestructiveMigration() // Fallback por si acaso
            .build().also { dbInstance = it }
        }
}


