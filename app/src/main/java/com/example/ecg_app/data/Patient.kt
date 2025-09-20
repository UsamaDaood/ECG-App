package com.example.ecg_app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class Patient(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val password: String, // for demo only (see README for security note)
    val dobEpochMs: Long,
    val gender: String,
    val weightKg: Float,
    val heightCm: Float
)