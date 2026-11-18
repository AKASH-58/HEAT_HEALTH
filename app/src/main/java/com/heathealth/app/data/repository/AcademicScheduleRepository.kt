package com.heathealth.app.data.repository

import com.heathealth.app.data.local.dao.AcademicEventDao
import com.heathealth.app.data.local.entity.AcademicEventEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class AcademicScheduleRepository(
    private val academicEventDao: AcademicEventDao
) {

    val allEventsFlow: Flow<List<AcademicEventEntity>> = academicEventDao.getAllEventsFlow()
    val pendingEventsFlow: Flow<List<AcademicEventEntity>> = academicEventDao.getPendingEventsFlow()

    suspend fun getAllEventsSync(): List<AcademicEventEntity> {
        return academicEventDao.getAllEventsSync()
    }

    suspend fun getEventById(id: String): AcademicEventEntity? {
        return academicEventDao.getEventById(id)
    }

    suspend fun insertEvent(
        title: String,
        subject: String,
        eventType: String,
        description: String? = null,
        dueDate: String,
        dueTime: String? = null,
        dueTimestamp: Long,
        estimatedPrepHours: Float,
        priority: String = "Medium"
    ): String {
        require(title.isNotBlank()) { "Event title cannot be empty" }
        require(subject.isNotBlank()) { "Subject name cannot be empty" }
        require(estimatedPrepHours >= 0.0f) { "Estimated prep hours cannot be negative" }

        val id = UUID.randomUUID().toString()
        val event = AcademicEventEntity(
            id = id,
            title = title.trim(),
            subject = subject.trim(),
            eventType = eventType.trim(),
            description = description?.trim(),
            dueDate = dueDate.trim(),
            dueTime = dueTime?.trim(),
            dueTimestamp = dueTimestamp,
            estimatedPrepHours = estimatedPrepHours,
            priority = priority.trim(),
            isCompleted = false,
            createdAt = System.currentTimeMillis()
        )
        academicEventDao.insertEvent(event)
        return id
    }

    suspend fun updateEvent(event: AcademicEventEntity): Boolean {
        require(event.title.isNotBlank()) { "Event title cannot be empty" }
        require(event.subject.isNotBlank()) { "Subject name cannot be empty" }
        require(event.estimatedPrepHours >= 0.0f) { "Estimated prep hours cannot be negative" }

        return academicEventDao.updateEvent(event) > 0
    }

    suspend fun deleteEvent(event: AcademicEventEntity): Boolean {
        return academicEventDao.deleteEvent(event) > 0
    }

    suspend fun deleteEventById(id: String): Boolean {
        return academicEventDao.deleteEventById(id) > 0
    }

    suspend fun setCompletionStatus(id: String, isCompleted: Boolean): Boolean {
        return academicEventDao.setCompletionStatus(id, isCompleted) > 0
    }

    suspend fun getEventsInDateRange(startMs: Long, endMs: Long): List<AcademicEventEntity> {
        return academicEventDao.getEventsBetweenTimestamps(startMs, endMs)
    }

    suspend fun getEventsForDate(date: String): List<AcademicEventEntity> {
        return academicEventDao.getEventsForDate(date)
    }
}
