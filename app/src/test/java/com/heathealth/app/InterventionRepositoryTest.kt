package com.heathealth.app

import com.heathealth.app.data.local.dao.InterventionDao
import com.heathealth.app.data.local.entity.InterventionEntity
import com.heathealth.app.data.model.InterventionCategory
import com.heathealth.app.data.model.InterventionPriority
import com.heathealth.app.data.model.InterventionStatus
import com.heathealth.app.data.model.PersonalizedIntervention
import com.heathealth.app.data.repository.InterventionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeInterventionDao : InterventionDao {
    private val memory = mutableMapOf<String, InterventionEntity>()

    override fun getAllInterventionsFlow(): Flow<List<InterventionEntity>> {
        return flowOf(memory.values.sortedByDescending { it.createdAt })
    }

    override suspend fun getAllInterventionsSync(): List<InterventionEntity> {
        return memory.values.sortedByDescending { it.createdAt }
    }

    override fun getActiveInterventionsFlow(): Flow<List<InterventionEntity>> {
        return flowOf(memory.values.filter { it.status == "ACTIVE" }.sortedByDescending { it.createdAt })
    }

    override suspend fun getActiveInterventionsSync(): List<InterventionEntity> {
        return memory.values.filter { it.status == "ACTIVE" }.sortedByDescending { it.createdAt }
    }

    override fun getInterventionsByStatusFlow(status: String): Flow<List<InterventionEntity>> {
        return flowOf(memory.values.filter { it.status == status })
    }

    override suspend fun getInterventionByFingerprint(fingerprint: String): InterventionEntity? {
        return memory.values.find { it.fingerprint == fingerprint }
    }

    override suspend fun getInterventionById(id: String): InterventionEntity? {
        return memory[id]
    }

    override suspend fun insertIntervention(intervention: InterventionEntity): Long {
        if (memory.containsKey(intervention.id)) return -1L
        memory[intervention.id] = intervention
        return 1L
    }

    override suspend fun updateStatus(id: String, status: String, completedAt: Long?): Int {
        val existing = memory[id] ?: return 0
        memory[id] = existing.copy(status = status, completedAt = completedAt)
        return 1
    }

    override suspend fun supersedeOutdatedInterventions(activeIds: List<String>): Int {
        var count = 0
        memory.forEach { (id, entity) ->
            if (entity.status == "ACTIVE" && id !in activeIds) {
                memory[id] = entity.copy(status = "SUPERSEDED")
                count++
            }
        }
        return count
    }

    override suspend fun deleteInterventionById(id: String): Int {
        return if (memory.remove(id) != null) 1 else 0
    }

    override suspend fun deleteAllInterventions(): Int {
        val size = memory.size
        memory.clear()
        return size
    }
}

class InterventionRepositoryTest {

    private lateinit var fakeDao: FakeInterventionDao
    private lateinit var repository: InterventionRepository

    @Before
    fun setUp() {
        fakeDao = FakeInterventionDao()
        repository = InterventionRepository(fakeDao)
    }

    @Test
    fun testSaveAndRetrieveIntervention() = runBlocking {
        val id = repository.saveIntervention(
            title = "Prioritize CS Exam",
            description = "Break into blocks",
            category = InterventionCategory.ACADEMIC_PLANNING,
            priority = InterventionPriority.HIGH,
            reason = "Major exam due in 2 days",
            recommendedAction = "Study 50 mins today",
            estimatedDurationMinutes = 50,
            relatedAcademicEventIds = listOf("evt_1"),
            fingerprint = "fp_int_1"
        )

        assertNotNull(id)
        val retrieved = repository.getInterventionById(id!!)
        assertNotNull(retrieved)
        assertEquals("Prioritize CS Exam", retrieved!!.title)
        assertEquals(InterventionStatus.ACTIVE, retrieved.status)
    }

    @Test
    fun testFingerprintDeduplication_SkipsDuplicateInsertion() = runBlocking {
        val id1 = repository.saveIntervention(
            title = "Sleep Routine",
            description = "Sleep 7.5h",
            category = InterventionCategory.SLEEP_RECOVERY,
            priority = InterventionPriority.MEDIUM,
            reason = "Short sleep",
            recommendedAction = "Sleep early",
            estimatedDurationMinutes = 15,
            relatedAcademicEventIds = emptyList(),
            fingerprint = "same_fp"
        )

        val id2 = repository.saveIntervention(
            title = "Sleep Routine",
            description = "Sleep 7.5h",
            category = InterventionCategory.SLEEP_RECOVERY,
            priority = InterventionPriority.MEDIUM,
            reason = "Short sleep",
            recommendedAction = "Sleep early",
            estimatedDurationMinutes = 15,
            relatedAcademicEventIds = emptyList(),
            fingerprint = "same_fp"
        )

        assertEquals(id1, id2)
        assertEquals(1, repository.getAllInterventionsSync().size)
    }

    @Test
    fun testCompleteAndDismissIntervention() = runBlocking {
        val id1 = repository.saveIntervention(
            title = "Action 1",
            description = "Desc",
            category = InterventionCategory.ACADEMIC_PLANNING,
            priority = InterventionPriority.HIGH,
            reason = "Reason",
            recommendedAction = "Action",
            estimatedDurationMinutes = 10,
            relatedAcademicEventIds = emptyList(),
            fingerprint = "fp_1"
        )

        val id2 = repository.saveIntervention(
            title = "Action 2",
            description = "Desc",
            category = InterventionCategory.STRESS_MANAGEMENT,
            priority = InterventionPriority.MEDIUM,
            reason = "Reason",
            recommendedAction = "Action",
            estimatedDurationMinutes = 10,
            relatedAcademicEventIds = emptyList(),
            fingerprint = "fp_2"
        )

        repository.updateStatus(id1!!, InterventionStatus.COMPLETED)
        repository.updateStatus(id2!!, InterventionStatus.DISMISSED)

        val completed = repository.getAllInterventionsSync().find { it.id == id1 }
        val dismissed = repository.getAllInterventionsSync().find { it.id == id2 }

        assertEquals(InterventionStatus.COMPLETED, completed?.status)
        assertNotNull(completed?.completedAt)

        assertEquals(InterventionStatus.DISMISSED, dismissed?.status)
    }

    @Test
    fun testOutdatedInterventionsSuperseded() = runBlocking {
        val item1 = PersonalizedIntervention(
            id = "",
            title = "Old Intervention",
            description = "Old desc",
            category = InterventionCategory.ENERGY_MANAGEMENT,
            priority = InterventionPriority.MEDIUM,
            reason = "Old reason",
            recommendedAction = "Old action",
            estimatedDurationMinutes = 15,
            relatedAcademicEventIds = emptyList(),
            fingerprint = "fp_old"
        )

        val item2 = PersonalizedIntervention(
            id = "",
            title = "New Intervention",
            description = "New desc",
            category = InterventionCategory.ENERGY_MANAGEMENT,
            priority = InterventionPriority.HIGH,
            reason = "New reason",
            recommendedAction = "New action",
            estimatedDurationMinutes = 20,
            relatedAcademicEventIds = emptyList(),
            fingerprint = "fp_new"
        )

        // First pass
        repository.updateActiveInterventions(listOf(item1))
        assertEquals(1, repository.getActiveInterventionsSync().size)

        // Second pass: item2 replaces item1 as current active recommendation
        repository.updateActiveInterventions(listOf(item2))

        val all = repository.getAllInterventionsSync()
        assertEquals(2, all.size)

        val old = all.find { it.fingerprint == "fp_old" }
        val new = all.find { it.fingerprint == "fp_new" }

        assertEquals(InterventionStatus.SUPERSEDED, old?.status)
        assertEquals(InterventionStatus.ACTIVE, new?.status)
    }
}
