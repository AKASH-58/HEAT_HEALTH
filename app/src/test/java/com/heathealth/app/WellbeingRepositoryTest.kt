package com.heathealth.app

import com.heathealth.app.data.local.dao.WellbeingEntryDao
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import com.heathealth.app.data.repository.WellbeingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeWellbeingEntryDao : WellbeingEntryDao {
    private val memory = mutableMapOf<String, WellbeingEntryEntity>()

    override fun getAllEntriesFlow(): Flow<List<WellbeingEntryEntity>> {
        return flowOf(memory.values.sortedByDescending { it.date })
    }

    override suspend fun getAllEntriesSync(): List<WellbeingEntryEntity> {
        return memory.values.sortedByDescending { it.date }
    }

    override suspend fun getEntryForDate(date: String): WellbeingEntryEntity? {
        return memory[date]
    }

    override fun getEntryForDateFlow(date: String): Flow<WellbeingEntryEntity?> {
        return flowOf(memory[date])
    }

    override suspend fun getRecentEntries(limit: Int): List<WellbeingEntryEntity> {
        return memory.values.sortedByDescending { it.date }.take(limit)
    }

    override suspend fun getEntriesInDateRange(startDate: String, endDate: String): List<WellbeingEntryEntity> {
        return memory.values.filter { it.date in startDate..endDate }.sortedBy { it.date }
    }

    override suspend fun insertOrUpdateEntry(entry: WellbeingEntryEntity): Long {
        memory[entry.date] = entry
        return 1L
    }

    override suspend fun deleteEntryForDate(date: String): Int {
        return if (memory.remove(date) != null) 1 else 0
    }

    override suspend fun deleteAllEntries(): Int {
        val size = memory.size
        memory.clear()
        return size
    }
}

class WellbeingRepositoryTest {

    private lateinit var fakeDao: FakeWellbeingEntryDao
    private lateinit var repository: WellbeingRepository

    @Before
    fun setUp() {
        fakeDao = FakeWellbeingEntryDao()
        repository = WellbeingRepository(fakeDao)
    }

    @Test
    fun testSaveAndRetrieveCheckIn() = runBlocking {
        val result = repository.saveCheckIn(
            date = "2025-05-01",
            sleepHours = 7.5f,
            studyHours = 4.0f,
            stressLevel = 5,
            energyLevel = 6,
            breakMinutes = 30,
            personalNotes = "Productive day"
        )
        assertTrue(result)

        val retrieved = repository.getEntryForDate("2025-05-01")
        assertNotNull(retrieved)
        assertEquals(7.5f, retrieved!!.sleepHours, 0.01f)
        assertEquals(5, retrieved.stressLevel)
        assertEquals("Productive day", retrieved.personalNotes)
    }

    @Test
    fun testUpdateExistingCheckIn_OverwritesDateRecord() = runBlocking {
        repository.saveCheckIn(
            date = "2025-05-01",
            sleepHours = 6.0f,
            studyHours = 3.0f,
            stressLevel = 6,
            energyLevel = 5,
            breakMinutes = 20
        )

        // Update same date
        repository.saveCheckIn(
            date = "2025-05-01",
            sleepHours = 8.0f,
            studyHours = 5.0f,
            stressLevel = 4,
            energyLevel = 7,
            breakMinutes = 40
        )

        val retrieved = repository.getEntryForDate("2025-05-01")
        assertNotNull(retrieved)
        assertEquals(8.0f, retrieved!!.sleepHours, 0.01f)
        assertEquals(4, retrieved.stressLevel)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInvalidSleepDuration_ThrowsException() {
        runBlocking {
            repository.saveCheckIn(
                date = "2025-05-01",
                sleepHours = 25.0f, // Invalid (>24)
                studyHours = 2.0f,
                stressLevel = 5,
                energyLevel = 5,
                breakMinutes = 10
            )
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInvalidStressLevel_ThrowsException() {
        runBlocking {
            repository.saveCheckIn(
                date = "2025-05-01",
                sleepHours = 7.0f,
                studyHours = 2.0f,
                stressLevel = 11, // Invalid (>10)
                energyLevel = 5,
                breakMinutes = 10
            )
        }
    }

    @Test
    fun testMissingCheckIn_ReturnsNull() = runBlocking {
        val entry = repository.getEntryForDate("2099-01-01")
        assertNull(entry)
    }
}
