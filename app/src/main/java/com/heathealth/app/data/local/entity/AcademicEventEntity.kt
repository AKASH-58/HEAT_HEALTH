package com.heathealth.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "academic_events",
    indices = [
        Index(value = ["dueTimestamp"]),
        Index(value = ["dueDate"]),
        Index(value = ["isCompleted"])
    ]
)
data class AcademicEventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subject: String,
    val eventType: String, // Assignment, Examination, Project, Presentation, Other
    val description: String? = null,
    val dueDate: String, // YYYY-MM-DD
    val dueTime: String? = null, // HH:mm
    val dueTimestamp: Long, // epoch millis
    val estimatedPrepHours: Float,
    val priority: String = "Medium", // Low, Medium, High
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
