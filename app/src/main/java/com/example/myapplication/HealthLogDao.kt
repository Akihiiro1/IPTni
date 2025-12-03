package com.example.myapplication

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: HealthLog)

    @Delete
    suspend fun delete(log: HealthLog)

    @Query("SELECT * FROM health_log_table ORDER BY id DESC")
    fun getAllLogs(): Flow<List<HealthLog>>
}
