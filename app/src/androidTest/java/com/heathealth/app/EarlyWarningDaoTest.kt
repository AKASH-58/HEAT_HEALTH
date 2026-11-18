package com.heathealth.app

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.heathealth.app.data.local.HeatHealthDatabase
import com.heathealth.app.data.local.entity.EarlyWarningEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EarlyWarningDaoTest {

    private lateinit var db: HeatHealthDatabase

    @Before
    fun createDb() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, HeatHealthDatabase::class.java).build()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun testInsertAndGetEarlyWarning() = runBlocking {
        val dao = db.earlyWarningDao()
        val warning = EarlyWarningEntity(
            id = "warn_1",
            category = "Academic Warning",
            riskLevel = "HIGH",
            riskScore = 85,
            title = "High Academic Pressure & Recovery Deficit",
            explanation = "Exams coincide with short sleep and high stress",
            contributingFactorsJson = "Factor 1|||Factor 2",
            recommendationsJson = "Rec 1|||Rec 2",
            createdAt = System.currentTimeMillis(),
            acknowledged = false,
            fingerprint = "fp_1"
        )
        dao.insertWarning(warning)

        val retrieved = dao.getWarningById("warn_1")
        assertNotNull(retrieved)
        assertEquals("HIGH", retrieved?.riskLevel)
        assertEquals(85, retrieved?.riskScore)

        val active = dao.getActiveWarningsFlow().first()
        assertEquals(1, active.size)
    }

    @Test
    fun testAcknowledgeEarlyWarning() = runBlocking {
        val dao = db.earlyWarningDao()
        val warning = EarlyWarningEntity(
            id = "warn_2",
            category = "Recovery Warning",
            riskLevel = "MODERATE",
            riskScore = 45,
            title = "Moderate Workload Advisory",
            explanation = "Explanation",
            contributingFactorsJson = "Factor 1",
            recommendationsJson = "Rec 1",
            createdAt = System.currentTimeMillis(),
            acknowledged = false,
            fingerprint = "fp_2"
        )
        dao.insertWarning(warning)

        val ackCount = dao.acknowledgeWarning("warn_2")
        assertEquals(1, ackCount)

        val active = dao.getActiveWarningsSync()
        assertTrue(active.isEmpty())

        val retrieved = dao.getWarningById("warn_2")
        assertTrue(retrieved?.acknowledged == true)
    }
}
