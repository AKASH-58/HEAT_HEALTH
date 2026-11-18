package com.heathealth.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "interventions",
    indices = [
        Index(value = ["status"]),
        Index(value = ["priority"]),
        Index(value = ["fingerprint"]),
        Index(value = ["category"])
    ]
)
data class InterventionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String, // ACADEMIC_PLANNING, SLEEP_RECOVERY, etc.
    val priority: String, // LOW, MEDIUM, HIGH
    val reason: String,
    val recommendedAction: String,
    val estimatedDurationMinutes: Int,
    val relatedAcademicEventIdsJson: String, // Formatted or comma/delimited
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "ACTIVE", // ACTIVE, COMPLETED, DISMISSED, SUPERSEDED
    val completedAt: Long? = null,
    val fingerprint: String
)
