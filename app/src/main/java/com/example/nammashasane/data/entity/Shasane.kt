package com.example.nammashasane.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shasane_table")
data class Shasane(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val imagePath: String? = null,
    // Dynamic fields: No more hardcoded "Mock" text
    val translation: String,
    val history: String
)