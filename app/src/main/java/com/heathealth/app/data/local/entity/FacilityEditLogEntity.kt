package com.heathealth.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "facility_edit_logs")
data class FacilityEditLogEntity(
    @PrimaryKey
    val id: String,
    val facilityId: String,
    val studentName: String = "Campus Contributor",
    val changedFields: String,
    val summary: String,
    val timestamp: String,
    val isoTimestamp: String,
    val previousStateJson: String? = null,
    val updatedStateJson: String? = null
)
