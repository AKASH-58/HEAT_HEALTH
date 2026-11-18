package com.heathealth.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.heathealth.app.data.local.entity.AcademicEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademicEventDao {

    @Query("SELECT * FROM academic_events ORDER BY dueTimestamp ASC")
    fun getAllEventsFlow(): Flow<List<AcademicEventEntity>>

    @Query("SELECT * FROM academic_events ORDER BY dueTimestamp ASC")
    suspend fun getAllEventsSync(): List<AcademicEventEntity>

    @Query("SELECT * FROM academic_events WHERE isCompleted = 0 ORDER BY dueTimestamp ASC")
    fun getPendingEventsFlow(): Flow<List<AcademicEventEntity>>

    @Query("SELECT * FROM academic_events WHERE id = :id")
    suspend fun getEventById(id: String): AcademicEventEntity?

    @Query("SELECT * FROM academic_events WHERE dueTimestamp >= :startMs AND dueTimestamp <= :endMs ORDER BY dueTimestamp ASC")
    suspend fun getEventsBetweenTimestamps(startMs: Long, endMs: Long): List<AcademicEventEntity>

    @Query("SELECT * FROM academic_events WHERE dueDate = :date ORDER BY dueTimestamp ASC")
    suspend fun getEventsForDate(date: String): List<AcademicEventEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEvent(event: AcademicEventEntity): Long

    @Update
    suspend fun updateEvent(event: AcademicEventEntity): Int

    @Delete
    suspend fun deleteEvent(event: AcademicEventEntity): Int

    @Query("DELETE FROM academic_events WHERE id = :id")
    suspend fun deleteEventById(id: String): Int

    @Query("UPDATE academic_events SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun setCompletionStatus(id: String, isCompleted: Boolean): Int

    @Query("DELETE FROM academic_events")
    suspend fun deleteAllEvents(): Int
}
