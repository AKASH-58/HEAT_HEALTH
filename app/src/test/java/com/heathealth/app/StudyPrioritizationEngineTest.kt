package com.heathealth.app

import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.util.StudyPrioritizationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class StudyPrioritizationEngineTest {

    private val today = LocalDate.of(2025, 5, 20)
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    @Test
    fun testApproachingExam_RanksAsTopPriorityTask() {
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Regular Homework",
                subject = "HIST101",
                eventType = "Assignment",
                dueDate = today.plusDays(6).format(dateFormatter),
                dueTimestamp = 1000L,
                estimatedPrepHours = 1.5f,
                priority = "Low"
            ),
            AcademicEventEntity(
                id = "2",
                title = "CS Final Examination",
                subject = "CS101",
                eventType = "Examination",
                dueDate = today.plusDays(1).format(dateFormatter), // Due tomorrow
                dueTimestamp = 2000L,
                estimatedPrepHours = 6.0f,
                priority = "High"
            )
        )

        val summary = StudyPrioritizationEngine.analyzeAndPrioritize(
            events = events,
            today = today
        )

        assertNotNull(summary.highestPriorityTask)
        assertEquals("CS Final Examination", summary.highestPriorityTask?.event?.title)
        assertEquals(1, summary.highestPriorityTask?.priorityRank)
        assertTrue(summary.highestPriorityTask?.urgencyScore!! >= 70)
    }

    @Test
    fun testOverloadedDaysDetection_GeneratesPacingAdvice() {
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Heavy Exam 1",
                subject = "MATH101",
                eventType = "Examination",
                dueDate = today.plusDays(2).format(dateFormatter),
                dueTimestamp = 1000L,
                estimatedPrepHours = 8.0f,
                priority = "High"
            )
        )

        val summary = StudyPrioritizationEngine.analyzeAndPrioritize(
            events = events,
            availableStudyHoursPerDay = 5.0f, // Cap is 5.0 hrs
            today = today
        )

        assertEquals(1, summary.overloadedDays.size)
        assertTrue("capacity" in summary.pacingAdvice.lowercase() || "workload" in summary.pacingAdvice.lowercase())
    }

    @Test
    fun testMissingPrepHours_HandlesGracefullyWithoutError() {
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Unscheduled Review",
                subject = "ENG101",
                eventType = "Assignment",
                dueDate = today.plusDays(3).format(dateFormatter),
                dueTimestamp = 1000L,
                estimatedPrepHours = 0.0f,
                priority = "Medium"
            )
        )

        val summary = StudyPrioritizationEngine.analyzeAndPrioritize(
            events = events,
            today = today
        )

        assertEquals(1, summary.prioritizedTasks.size)
        assertEquals(0.0f, summary.totalPendingPrepHours, 0.01f)
    }
}
