package com.heathealth.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.heathealth.app.data.local.entity.InterventionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InterventionDao {

    @Query("SELECT * FROM interventions ORDER BY createdAt DESC")
    fun getAllInterventionsFlow(): Flow<List<InterventionEntity>>

    @Query("SELECT * FROM interventions ORDER BY createdAt DESC")
    suspend fun getAllInterventionsSync(): List<InterventionEntity>

    @Query("SELECT * FROM interventions WHERE status = 'ACTIVE' ORDER BY priority DESC, createdAt DESC")
    fun getActiveInterventionsFlow(): Flow<List<InterventionEntity>>

    @Query("SELECT * FROM interventions WHERE status = 'ACTIVE' ORDER BY priority DESC, createdAt DESC")
    suspend fun getActiveInterventionsSync(): List<InterventionEntity>

    @Query("SELECT * FROM interventions WHERE status = :status ORDER BY createdAt DESC")
    fun getInterventionsByStatusFlow(status: String): Flow<List<InterventionEntity>>

    @Query("SELECT * FROM interventions WHERE fingerprint = :fingerprint LIMIT 1")
    suspend fun getInterventionByFingerprint(fingerprint: String): InterventionEntity?

    @Query("SELECT * FROM interventions WHERE id = :id LIMIT 1")
    suspend fun getInterventionById(id: String): InterventionEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIntervention(intervention: InterventionEntity): Long

    @Query("UPDATE interventions SET status = :status, completedAt = :completedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, completedAt: Long? = System.currentTimeMillis()): Int

    @Query("UPDATE interventions SET status = 'SUPERSEDED' WHERE status = 'ACTIVE' AND id NOT IN (:activeIds)")
    suspend fun supersedeOutdatedInterventions(activeIds: List<String>): Int

    @Query("DELETE FROM interventions WHERE id = :id")
    suspend fun deleteInterventionById(id: String): Int

    @Query("DELETE FROM interventions")
    suspend fun deleteAllInterventions(): Int
}
