package com.heathealth.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "wellbeing_entries",
    indices = [
        Index(value = ["date"])
    ]
)
data class WellbeingEntryEntity(
    @PrimaryKey val date: String, // YYYY-MM-DD
    val sleepHours: Float,
    val studyHours: Float,
    val stressLevel: Int, // 1-10
    val energyLevel: Int, // 1-10
    val breakMinutes: Int,
    val personalNotes: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
