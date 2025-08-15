package com.example.seguridadsrrobot.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SecurityEventEntity::class, UserEntity::class, PhotoEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun securityEventDao(): SecurityEventDao
    abstract fun userDao(): UserDao
    abstract fun photoDao(): PhotoDao
}


