package com.heathealth.app.data.repository

import com.heathealth.app.data.local.dao.InterventionDao
import com.heathealth.app.data.local.entity.InterventionEntity
import com.heathealth.app.data.model.InterventionCategory
import com.heathealth.app.data.model.InterventionPriority
import com.heathealth.app.data.model.InterventionStatus
import com.heathealth.app.data.model.PersonalizedIntervention
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

class InterventionRepository(
    private val interventionDao: InterventionDao
) {

    private val saveMutex = Mutex()

    val allInterventionsFlow: Flow<List<InterventionEntity>> = interventionDao.getAllInterventionsFlow()
    val activeInterventionsFlow: Flow<List<InterventionEntity>> = interventionDao.getActiveInterventionsFlow()

    suspend fun getActiveInterventionsSync(): List<PersonalizedIntervention> {
        return interventionDao.getActiveInterventionsSync().map { it.toDomainModel() }
    }

    suspend fun getAllInterventionsSync(): List<PersonalizedIntervention> {
        return interventionDao.getAllInterventionsSync().map { it.toDomainModel() }
    }

    suspend fun getInterventionById(id: String): PersonalizedIntervention? {
        return interventionDao.getInterventionById(id)?.toDomainModel()
    }

    suspend fun updateStatus(id: String, newStatus: InterventionStatus): Boolean {
        val completedAt = if (newStatus == InterventionStatus.COMPLETED) System.currentTimeMillis() else null
        return interventionDao.updateStatus(id, newStatus.name, completedAt) > 0
    }

    suspend fun saveIntervention(
        title: String,
        description: String,
        category: InterventionCategory,
        priority: InterventionPriority,
        reason: String,
        recommendedAction: String,
        estimatedDurationMinutes: Int,
        relatedAcademicEventIds: List<String>,
        fingerprint: String
    ): String? = saveMutex.withLock {
        // Deduplication Check
        val existing = interventionDao.getInterventionByFingerprint(fingerprint)
        if (existing != null) {
            return existing.id
        }

        val id = UUID.randomUUID().toString()
        val entity = InterventionEntity(
            id = id,
            title = title,
            description = description,
            category = category.name,
            priority = priority.name,
            reason = reason,
            recommendedAction = recommendedAction,
            estimatedDurationMinutes = estimatedDurationMinutes,
            relatedAcademicEventIdsJson = relatedAcademicEventIds.joinToString("|||"),
            createdAt = System.currentTimeMillis(),
            status = InterventionStatus.ACTIVE.name,
            completedAt = null,
            fingerprint = fingerprint
        )

        val insertedRow = interventionDao.insertIntervention(entity)
        return if (insertedRow >= 0) id else null
    }

    suspend fun updateActiveInterventions(
        generatedInterventions: List<PersonalizedIntervention>
    ): List<String> {
        val activeIds = mutableListOf<String>()
        for (item in generatedInterventions) {
            val id = saveIntervention(
                title = item.title,
                description = item.description,
                category = item.category,
                priority = item.priority,
                reason = item.reason,
                recommendedAction = item.recommendedAction,
                estimatedDurationMinutes = item.estimatedDurationMinutes,
                relatedAcademicEventIds = item.relatedAcademicEventIds,
                fingerprint = item.fingerprint
            )
            if (id != null) {
                activeIds.add(id)
            }
        }

        // Outdated active interventions whose conditions no longer apply transition to SUPERSEDED
        if (activeIds.isNotEmpty()) {
            interventionDao.supersedeOutdatedInterventions(activeIds)
        }
        return activeIds
    }

    companion object {
        fun InterventionEntity.toDomainModel(): PersonalizedIntervention {
            val eventIds = if (relatedAcademicEventIdsJson.isBlank()) emptyList() else relatedAcademicEventIdsJson.split("|||")
            return PersonalizedIntervention(
                id = id,
                title = title,
                description = description,
                category = try { InterventionCategory.valueOf(category) } catch (e: Exception) { InterventionCategory.GENERAL_WELLBEING },
                priority = try { InterventionPriority.valueOf(priority) } catch (e: Exception) { InterventionPriority.LOW },
                reason = reason,
                recommendedAction = recommendedAction,
                estimatedDurationMinutes = estimatedDurationMinutes,
                relatedAcademicEventIds = eventIds,
                createdAt = createdAt,
                status = try { InterventionStatus.valueOf(status) } catch (e: Exception) { InterventionStatus.ACTIVE },
                completedAt = completedAt,
                fingerprint = fingerprint
            )
        }
    }
}
