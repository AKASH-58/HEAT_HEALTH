package com.heathealth.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.heathealth.app.data.local.entity.EarlyWarningEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EarlyWarningDao {

    @Query("SELECT * FROM early_warnings ORDER BY createdAt DESC")
    fun getAllWarningsFlow(): Flow<List<EarlyWarningEntity>>

    @Query("SELECT * FROM early_warnings ORDER BY createdAt DESC")
    suspend fun getAllWarningsSync(): List<EarlyWarningEntity>

    @Query("SELECT * FROM early_warnings WHERE acknowledged = 0 ORDER BY createdAt DESC")
    fun getActiveWarningsFlow(): Flow<List<EarlyWarningEntity>>

    @Query("SELECT * FROM early_warnings WHERE acknowledged = 0 ORDER BY createdAt DESC")
    suspend fun getActiveWarningsSync(): List<EarlyWarningEntity>

    @Query("SELECT * FROM early_warnings WHERE riskLevel = :riskLevel ORDER BY createdAt DESC")
    fun getWarningsByRiskLevelFlow(riskLevel: String): Flow<List<EarlyWarningEntity>>

    @Query("SELECT * FROM early_warnings WHERE fingerprint = :fingerprint LIMIT 1")
    suspend fun getWarningByFingerprint(fingerprint: String): EarlyWarningEntity?

    @Query("SELECT * FROM early_warnings WHERE id = :id LIMIT 1")
    suspend fun getWarningById(id: String): EarlyWarningEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWarning(warning: EarlyWarningEntity): Long

    @Query("UPDATE early_warnings SET acknowledged = 1, acknowledgedAt = :acknowledgedAt WHERE id = :id")
    suspend fun acknowledgeWarning(id: String, acknowledgedAt: Long = System.currentTimeMillis()): Int

    @Query("DELETE FROM early_warnings WHERE id = :id")
    suspend fun deleteWarningById(id: String): Int

    @Query("DELETE FROM early_warnings")
    suspend fun deleteAllWarnings(): Int
}
