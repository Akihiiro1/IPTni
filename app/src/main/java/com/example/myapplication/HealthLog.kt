package com.example.myapplication

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_log_table")
data class HealthLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val date: String,
    val weight: String,
    val note: String
)
