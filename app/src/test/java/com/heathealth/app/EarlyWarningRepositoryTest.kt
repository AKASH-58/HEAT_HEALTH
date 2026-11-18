package com.heathealth.app

import com.heathealth.app.data.local.dao.EarlyWarningDao
import com.heathealth.app.data.local.entity.EarlyWarningEntity
import com.heathealth.app.data.repository.EarlyWarningRepository
import com.heathealth.app.util.EarlyWarningEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeEarlyWarningDao : EarlyWarningDao {
    private val memory = mutableMapOf<String, EarlyWarningEntity>()

    override fun getAllWarningsFlow(): Flow<List<EarlyWarningEntity>> {
        return flowOf(memory.values.sortedByDescending { it.createdAt })
    }

    override suspend fun getAllWarningsSync(): List<EarlyWarningEntity> {
        return memory.values.sortedByDescending { it.createdAt }
    }

    override fun getActiveWarningsFlow(): Flow<List<EarlyWarningEntity>> {
        return flowOf(memory.values.filter { !it.acknowledged }.sortedByDescending { it.createdAt })
    }

    override suspend fun getActiveWarningsSync(): List<EarlyWarningEntity> {
        return memory.values.filter { !it.acknowledged }.sortedByDescending { it.createdAt }
    }

    override fun getWarningsByRiskLevelFlow(riskLevel: String): Flow<List<EarlyWarningEntity>> {
        return flowOf(memory.values.filter { it.riskLevel.equals(riskLevel, ignoreCase = true) })
    }

    override suspend fun getWarningByFingerprint(fingerprint: String): EarlyWarningEntity? {
        return memory.values.find { it.fingerprint == fingerprint }
    }

    override suspend fun getWarningById(id: String): EarlyWarningEntity? {
        return memory[id]
    }

    override suspend fun insertWarning(warning: EarlyWarningEntity): Long {
        if (memory.containsKey(warning.id)) return -1L
        memory[warning.id] = warning
        return 1L
    }

    override suspend fun acknowledgeWarning(id: String, acknowledgedAt: Long): Int {
        val existing = memory[id] ?: return 0
        memory[id] = existing.copy(acknowledged = true, acknowledgedAt = acknowledgedAt)
        return 1
    }

    override suspend fun deleteWarningById(id: String): Int {
        return if (memory.remove(id) != null) 1 else 0
    }

    override suspend fun deleteAllWarnings(): Int {
        val size = memory.size
        memory.clear()
        return size
    }
}

class EarlyWarningRepositoryTest {

    private lateinit var fakeDao: FakeEarlyWarningDao
    private lateinit var repository: EarlyWarningRepository

    @Before
    fun setUp() {
        fakeDao = FakeEarlyWarningDao()
        repository = EarlyWarningRepository(fakeDao)
    }

    @Test
    fun testSaveAndRetrieveWarning() = runBlocking {
        val id = repository.saveWarning(
            category = "Academic Warning",
            riskLevel = "HIGH",
            riskScore = 75,
            title = "High Workload & Sleep Deficit",
            explanation = "Exams coincide with short sleep",
            contributingFactors = listOf("Exam in 2 days", "Sleep 4.5h"),
            recommendations = listOf("Plan rest breaks"),
            fingerprint = "fp_test_1"
        )

        assertNotNull(id)
        val retrieved = repository.getWarningById(id!!)
        assertNotNull(retrieved)
        assertEquals("HIGH", retrieved!!.riskLevel)
        assertEquals(75, retrieved.riskScore)
        assertEquals(2, retrieved.contributingFactors.size)
    }

    @Test
    fun testDuplicateFingerprintPrevention() = runBlocking {
        val id1 = repository.saveWarning(
            category = "Academic Warning",
            riskLevel = "MODERATE",
            riskScore = 40,
            title = "Moderate Workload Advisory",
            explanation = "First alert",
            contributingFactors = listOf("Factor 1"),
            recommendations = listOf("Rec 1"),
            fingerprint = "same_fingerprint"
        )

        val id2 = repository.saveWarning(
            category = "Academic Warning",
            riskLevel = "MODERATE",
            riskScore = 40,
            title = "Moderate Workload Advisory",
            explanation = "Second duplicate alert attempt",
            contributingFactors = listOf("Factor 1"),
            recommendations = listOf("Rec 1"),
            fingerprint = "same_fingerprint"
        )

        assertEquals(id1, id2) // Returns existing warning ID instead of inserting duplicate
        val all = repository.getAllWarningsSync()
        assertEquals(1, all.size)
    }

    @Test
    fun testAcknowledgeWarning() = runBlocking {
        val id = repository.saveWarning(
            category = "Academic Warning",
            riskLevel = "HIGH",
            riskScore = 80,
            title = "Warning to Acknowledge",
            explanation = "Explanation",
            contributingFactors = listOf("Factor"),
            recommendations = listOf("Rec"),
            fingerprint = "fp_ack"
        )

        var active = repository.getActiveWarningsSync()
        assertEquals(1, active.size)

        val ackResult = repository.acknowledgeWarning(id!!)
        assertTrue(ackResult)

        active = repository.getActiveWarningsSync()
        assertTrue(active.isEmpty())

        val all = repository.getAllWarningsSync()
        assertEquals(1, all.size)
        assertTrue(all[0].acknowledged)
    }

    @Test
    fun testNoImmediateRegenerationAfterAcknowledgement() = runBlocking {
        val fp = "fp_ack_test"
        val id = repository.saveWarning(
            category = "Academic Warning",
            riskLevel = "MODERATE",
            riskScore = 45,
            title = "Moderate Workload Advisory",
            explanation = "Explanation",
            contributingFactors = listOf("Factor 1"),
            recommendations = listOf("Rec 1"),
            fingerprint = fp
        )

        // User acknowledges warning
        repository.acknowledgeWarning(id!!)

        // Active list should now be empty
        assertEquals(0, repository.getActiveWarningsSync().size)

        // Attempting to save warning with same fingerprint on same date
        val idAgain = repository.saveWarning(
            category = "Academic Warning",
            riskLevel = "MODERATE",
            riskScore = 45,
            title = "Moderate Workload Advisory",
            explanation = "Explanation",
            contributingFactors = listOf("Factor 1"),
            recommendations = listOf("Rec 1"),
            fingerprint = fp
        )

        assertEquals(id, idAgain)
        assertEquals(0, repository.getActiveWarningsSync().size) // Active list remains empty!
        assertEquals(1, repository.getAllWarningsSync().size) // Total count is still 1
    }

    @Test
    fun testNewWarningGeneratedWhenFactorsMateriallyChange() = runBlocking {
        val dateStr = "2025-05-15"
        val fp1 = EarlyWarningEngine.generateFingerprint("Category", "MODERATE", listOf("Factor 1"), dateStr)
        val fp2 = EarlyWarningEngine.generateFingerprint("Category", "HIGH", listOf("Factor 1", "Critically short sleep"), dateStr)

        assertNotEquals(fp1, fp2)

        val id1 = repository.saveWarning(
            category = "Category",
            riskLevel = "MODERATE",
            riskScore = 40,
            title = "Moderate Warning",
            explanation = "Expl 1",
            contributingFactors = listOf("Factor 1"),
            recommendations = listOf("Rec 1"),
            fingerprint = fp1
        )

        val id2 = repository.saveWarning(
            category = "Category",
            riskLevel = "HIGH",
            riskScore = 75,
            title = "High Risk Warning",
            explanation = "Expl 2",
            contributingFactors = listOf("Factor 1", "Critically short sleep"),
            recommendations = listOf("Rec 1", "Rec 2"),
            fingerprint = fp2
        )

        assertNotEquals(id1, id2)
        assertEquals(2, repository.getAllWarningsSync().size)
    }
}
