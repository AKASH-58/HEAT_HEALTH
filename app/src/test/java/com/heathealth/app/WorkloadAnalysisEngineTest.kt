package com.heathealth.app

import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.util.WorkloadAnalysisEngine
import com.heathealth.app.util.WorkloadStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class WorkloadAnalysisEngineTest {

    private val today = LocalDate.of(2025, 5, 10)
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    @Test
    fun testNoAcademicEvents_ReturnsLightWorkload() {
        val result = WorkloadAnalysisEngine.analyzeWorkload(
            events = emptyList(),
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 6.0f,
            today = today
        )

        assertEquals(0.0f, result.total7DayPrepHours, 0.01f)
        assertEquals(0, result.upcomingDeadlinesCount)
        assertEquals(0, result.overdueEventsCount)
        assertEquals(0, result.busyDaysCount)
        assertEquals(0, result.overloadedDaysCount)
        assertEquals(WorkloadStatus.LIGHT, result.overallWorkloadStatus)
        assertTrue(result.categoryBreakdown.isEmpty())
        assertNull(result.topWorkloadContributor)
    }

    @Test
    fun testOneAcademicEvent_CalculatesExactPrepAndStatus() {
        val dateStr = today.plusDays(2).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Physics Lab Report",
                subject = "PHYS101",
                eventType = "Laboratory Submission",
                dueDate = dateStr,
                dueTimestamp = 1000L,
                estimatedPrepHours = 3.5f,
                priority = "Medium"
            )
        )

        val result = WorkloadAnalysisEngine.analyzeWorkload(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 6.0f,
            today = today
        )

        assertEquals(3.5f, result.total7DayPrepHours, 0.01f)
        assertEquals(1, result.upcomingDeadlinesCount)
        assertEquals(0, result.overdueEventsCount)
        assertEquals(WorkloadStatus.LIGHT, result.overallWorkloadStatus)
        assertEquals(1, result.categoryBreakdown.size)
        assertEquals("Laboratory Submission", result.categoryBreakdown[0].eventType)
        assertEquals(3.5f, result.categoryBreakdown[0].totalPrepHours, 0.01f)
        assertNotNull(result.topWorkloadContributor)
        assertEquals("Physics Lab Report", result.topWorkloadContributor?.title)
    }

    @Test
    fun testMultipleEventsOnSameDay_IdentifiesBusyDayAndOverload() {
        val dateStr = today.plusDays(1).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(id = "1", title = "CS Midterm", subject = "CS101", eventType = "Examination", dueDate = dateStr, dueTimestamp = 1000L, estimatedPrepHours = 5.0f, priority = "High"),
            AcademicEventEntity(id = "2", title = "Math Quiz", subject = "MATH101", eventType = "Examination", dueDate = dateStr, dueTimestamp = 1001L, estimatedPrepHours = 4.0f, priority = "High")
        )

        val result = WorkloadAnalysisEngine.analyzeWorkload(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 6.0f,
            today = today
        )

        assertEquals(9.0f, result.total7DayPrepHours, 0.01f)
        assertEquals(2, result.upcomingDeadlinesCount)
        assertEquals(1, result.overloadedDaysCount)
        assertEquals(1, result.busyDaysCount)

        val dayWorkload = result.dailyWorkloads.first { it.date == dateStr }
        assertTrue(dayWorkload.isOverloaded)
        assertTrue(dayWorkload.isBusyDay)
        assertNotNull(dayWorkload.busyReason)
        assertTrue("exceeds target daily capacity" in dayWorkload.busyReason!!.lowercase())
    }

    @Test
    fun testEventsAcrossDifferentDays_CalculatesDailyDistribution() {
        val events = listOf(
            AcademicEventEntity(id = "1", title = "Task 1", subject = "CS1", eventType = "Assignment", dueDate = today.plusDays(0).format(dateFormatter), dueTimestamp = 1000L, estimatedPrepHours = 2.0f),
            AcademicEventEntity(id = "2", title = "Task 2", subject = "CS2", eventType = "Project", dueDate = today.plusDays(3).format(dateFormatter), dueTimestamp = 2000L, estimatedPrepHours = 6.0f),
            AcademicEventEntity(id = "3", title = "Task 3", subject = "CS3", eventType = "Presentation", dueDate = today.plusDays(5).format(dateFormatter), dueTimestamp = 3000L, estimatedPrepHours = 3.0f)
        )

        val result = WorkloadAnalysisEngine.analyzeWorkload(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 5.0f,
            today = today
        )

        assertEquals(11.0f, result.total7DayPrepHours, 0.01f)
        assertEquals(3, result.upcomingDeadlinesCount)
        assertEquals(7, result.dailyWorkloads.size)
        assertEquals(WorkloadStatus.HEAVY, result.overallWorkloadStatus) // Overloaded day 3 bumps status to HEAVY
    }

    @Test
    fun testMissingPreparationHours_HandledAsZeroWithoutError() {
        val dateStr = today.plusDays(2).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(id = "1", title = "Unestimated Task", subject = "BIO101", eventType = "Other", dueDate = dateStr, dueTimestamp = 1000L, estimatedPrepHours = 0.0f)
        )

        val result = WorkloadAnalysisEngine.analyzeWorkload(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 6.0f,
            today = today
        )

        assertEquals(0.0f, result.total7DayPrepHours, 0.01f)
        assertEquals(1, result.upcomingDeadlinesCount)
        assertEquals(WorkloadStatus.LIGHT, result.overallWorkloadStatus)
    }

    @Test
    fun testCompletedEvents_ExcludedFromPendingWorkload() {
        val dateStr = today.plusDays(1).format(dateFormatter)
        val events = listOf(
            AcademicEventEntity(id = "1", title = "Completed Task", subject = "CS101", eventType = "Assignment", dueDate = dateStr, dueTimestamp = 1000L, estimatedPrepHours = 10.0f, isCompleted = true),
            AcademicEventEntity(id = "2", title = "Active Task", subject = "CS101", eventType = "Assignment", dueDate = dateStr, dueTimestamp = 1001L, estimatedPrepHours = 2.0f, isCompleted = false)
        )

        val result = WorkloadAnalysisEngine.analyzeWorkload(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 6.0f,
            today = today
        )

        assertEquals(2.0f, result.total7DayPrepHours, 0.01f)
        assertEquals(1, result.upcomingDeadlinesCount)
    }

    @Test
    fun testOverdueAndPastDeadlines_FlaggedAsOverdue() {
        val pastDateStr = today.minusDays(2).format(dateFormatter)
        val futureDateStr = today.plusDays(2).format(dateFormatter)

        val events = listOf(
            AcademicEventEntity(id = "1", title = "Overdue Assignment", subject = "ENG101", eventType = "Assignment", dueDate = pastDateStr, dueTimestamp = 500L, estimatedPrepHours = 4.0f, isCompleted = false),
            AcademicEventEntity(id = "2", title = "Future Assignment", subject = "ENG101", eventType = "Assignment", dueDate = futureDateStr, dueTimestamp = 2000L, estimatedPrepHours = 3.0f, isCompleted = false)
        )

        val result = WorkloadAnalysisEngine.analyzeWorkload(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 6.0f,
            today = today
        )

        assertEquals(1, result.overdueEventsCount)
        assertEquals(WorkloadStatus.OVERLOADED, result.overallWorkloadStatus) // Overdue events bump status to OVERLOADED
    }

    @Test
    fun testDateBoundaryConditions_Only7DaysIncludedInTotal() {
        val day0 = today.format(dateFormatter)
        val day6 = today.plusDays(6).format(dateFormatter)
        val day7 = today.plusDays(7).format(dateFormatter) // Outside 7-day window

        val events = listOf(
            AcademicEventEntity(id = "1", title = "Day 0", subject = "S1", eventType = "Assignment", dueDate = day0, dueTimestamp = 1000L, estimatedPrepHours = 2.0f),
            AcademicEventEntity(id = "2", title = "Day 6", subject = "S2", eventType = "Assignment", dueDate = day6, dueTimestamp = 2000L, estimatedPrepHours = 3.0f),
            AcademicEventEntity(id = "3", title = "Day 7", subject = "S3", eventType = "Assignment", dueDate = day7, dueTimestamp = 3000L, estimatedPrepHours = 5.0f)
        )

        val result = WorkloadAnalysisEngine.analyzeWorkload(
            events = events,
            recentCheckIns = emptyList(),
            availableStudyHoursPerDay = 6.0f,
            today = today
        )

        assertEquals(5.0f, result.total7DayPrepHours, 0.01f) // Only Day 0 (2h) + Day 6 (3h)
        assertEquals(2, result.upcomingDeadlinesCount)
    }
}
