package com.heathealth.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.heathealth.app.data.local.entity.FacilityEditLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FacilityEditLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEditLogs(logs: List<FacilityEditLogEntity>)

    @Query("SELECT * FROM facility_edit_logs WHERE facilityId = :facilityId ORDER BY isoTimestamp DESC")
    fun getEditLogsForFacility(facilityId: String): Flow<List<FacilityEditLogEntity>>

    @Query("DELETE FROM facility_edit_logs")
    suspend fun clearAllLogs()
}
