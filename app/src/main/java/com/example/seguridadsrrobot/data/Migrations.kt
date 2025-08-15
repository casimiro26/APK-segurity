package com.example.seguridadsrrobot.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Agregar las nuevas columnas a la tabla users
        database.execSQL("ALTER TABLE users ADD COLUMN email TEXT DEFAULT ''")
        database.execSQL("ALTER TABLE users ADD COLUMN password TEXT DEFAULT ''")
        database.execSQL("ALTER TABLE users ADD COLUMN createdAt INTEGER DEFAULT 0")
    }
}
