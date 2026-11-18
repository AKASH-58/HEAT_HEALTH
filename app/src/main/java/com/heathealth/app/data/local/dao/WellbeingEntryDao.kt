package com.heathealth.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WellbeingEntryDao {

    @Query("SELECT * FROM wellbeing_entries ORDER BY date DESC")
    fun getAllEntriesFlow(): Flow<List<WellbeingEntryEntity>>

    @Query("SELECT * FROM wellbeing_entries ORDER BY date DESC")
    suspend fun getAllEntriesSync(): List<WellbeingEntryEntity>

    @Query("SELECT * FROM wellbeing_entries WHERE date = :date LIMIT 1")
    suspend fun getEntryForDate(date: String): WellbeingEntryEntity?

    @Query("SELECT * FROM wellbeing_entries WHERE date = :date LIMIT 1")
    fun getEntryForDateFlow(date: String): Flow<WellbeingEntryEntity?>

    @Query("SELECT * FROM wellbeing_entries ORDER BY date DESC LIMIT :limit")
    suspend fun getRecentEntries(limit: Int): List<WellbeingEntryEntity>

    @Query("SELECT * FROM wellbeing_entries WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    suspend fun getEntriesInDateRange(startDate: String, endDate: String): List<WellbeingEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateEntry(entry: WellbeingEntryEntity): Long

    @Query("DELETE FROM wellbeing_entries WHERE date = :date")
    suspend fun deleteEntryForDate(date: String): Int

    @Query("DELETE FROM wellbeing_entries")
    suspend fun deleteAllEntries(): Int
}
