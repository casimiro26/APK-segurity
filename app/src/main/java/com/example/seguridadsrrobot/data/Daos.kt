package com.example.seguridadsrrobot.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SecurityEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: SecurityEventEntity)

    @Query("SELECT * FROM security_events WHERE userId = :userId ORDER BY timestampMillis DESC LIMIT :limit")
    fun getRecentEvents(userId: Long, limit: Int = 100): Flow<List<SecurityEventEntity>>

    @Query("SELECT AVG(intensity) FROM security_events WHERE userId = :userId")
    fun getAverageIntensity(userId: Long): Flow<Double?>
}

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE id = :id")
    fun observeUser(id: Long): Flow<UserEntity?>
    
    @Query("SELECT * FROM users WHERE username = :username")
    suspend fun getUserByUsername(username: String): UserEntity?
    
    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Long): UserEntity?
}

@Dao
interface PhotoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(photo: PhotoEntity)

    @Query("SELECT * FROM photos WHERE userId = :userId ORDER BY timestampMillis DESC LIMIT :limit")
    fun getRecentPhotos(userId: Long, limit: Int = 50): Flow<List<PhotoEntity>>
}


