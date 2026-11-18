package com.heathealth.app

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.heathealth.app.data.local.HeatHealthDatabase
import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AcademicEventDaoTest {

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
    fun testInsertAndGetAcademicEvent() = runBlocking {
        val dao = db.academicEventDao()
        val event = AcademicEventEntity(
            id = "evt_1",
            title = "CS Final Exam",
            subject = "Computer Science",
            eventType = "Examination",
            description = "Final comprehensive exam",
            dueDate = "2025-05-10",
            dueTime = "09:00",
            dueTimestamp = 1746867600000L,
            estimatedPrepHours = 6.0f,
            priority = "High"
        )
        dao.insertEvent(event)

        val retrieved = dao.getEventById("evt_1")
        assertNotNull(retrieved)
        assertEquals("CS Final Exam", retrieved?.title)
        assertEquals("Examination", retrieved?.eventType)
        assertEquals(6.0f, retrieved?.estimatedPrepHours)
    }

    @Test
    fun testUpdateAcademicEvent() = runBlocking {
        val dao = db.academicEventDao()
        val event = AcademicEventEntity(
            id = "evt_2",
            title = "Draft Essay",
            subject = "English",
            eventType = "Assignment",
            dueDate = "2025-05-02",
            dueTimestamp = 1746172800000L,
            estimatedPrepHours = 2.0f,
            priority = "Medium"
        )
        dao.insertEvent(event)

        val updated = event.copy(title = "Final Revised Essay", estimatedPrepHours = 3.5f)
        dao.updateEvent(updated)

        val retrieved = dao.getEventById("evt_2")
        assertEquals("Final Revised Essay", retrieved?.title)
        assertEquals(3.5f, retrieved?.estimatedPrepHours)
    }

    @Test
    fun testDeleteAcademicEvent() = runBlocking {
        val dao = db.academicEventDao()
        val event = AcademicEventEntity(
            id = "evt_3",
            title = "Lab Report",
            subject = "Physics",
            eventType = "Assignment",
            dueDate = "2025-05-03",
            dueTimestamp = 1746259200000L,
            estimatedPrepHours = 1.5f
        )
        dao.insertEvent(event)
        dao.deleteEventById("evt_3")

        val retrieved = dao.getEventById("evt_3")
        assertNull(retrieved)
    }

    @Test
    fun testToggleCompletionStatus() = runBlocking {
        val dao = db.academicEventDao()
        val event = AcademicEventEntity(
            id = "evt_4",
            title = "Presentation Slides",
            subject = "Seminar",
            eventType = "Presentation",
            dueDate = "2025-05-04",
            dueTimestamp = 1746345600000L,
            estimatedPrepHours = 2.0f,
            isCompleted = false
        )
        dao.insertEvent(event)
        dao.setCompletionStatus("evt_4", true)

        val retrieved = dao.getEventById("evt_4")
        assertTrue(retrieved?.isCompleted == true)

        val pendingList = dao.getPendingEventsFlow().first()
        assertTrue(pendingList.none { it.id == "evt_4" })
    }

    @Test
    fun testInsertAndGetWellbeingEntry() = runBlocking {
        val dao = db.wellbeingEntryDao()
        val entry = WellbeingEntryEntity(
            date = "2025-05-01",
            sleepHours = 7.0f,
            studyHours = 5.0f,
            stressLevel = 4,
            energyLevel = 7,
            breakMinutes = 45,
            personalNotes = "Felt focused"
        )
        dao.insertOrUpdateEntry(entry)

        val retrieved = dao.getEntryForDate("2025-05-01")
        assertNotNull(retrieved)
        assertEquals(7.0f, retrieved?.sleepHours)
        assertEquals(4, retrieved?.stressLevel)
        assertEquals("Felt focused", retrieved?.personalNotes)
    }
}
