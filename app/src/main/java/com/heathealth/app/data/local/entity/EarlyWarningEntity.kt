package com.heathealth.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "early_warnings",
    indices = [
        Index(value = ["riskLevel"]),
        Index(value = ["acknowledged"]),
        Index(value = ["fingerprint"])
    ]
)
data class EarlyWarningEntity(
    @PrimaryKey val id: String,
    val category: String,
    val riskLevel: String, // LOW, MODERATE, HIGH, INSUFFICIENT_DATA
    val riskScore: Int, // 0 - 100
    val title: String,
    val explanation: String,
    val contributingFactorsJson: String, // Formatted or JSON array
    val recommendationsJson: String, // Formatted or JSON array
    val createdAt: Long = System.currentTimeMillis(),
    val acknowledged: Boolean = false,
    val acknowledgedAt: Long? = null,
    val fingerprint: String
)
