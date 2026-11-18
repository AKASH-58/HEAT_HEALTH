package com.heathealth.app

import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity
import com.heathealth.app.util.StudentTrendAnalyzer
import com.heathealth.app.util.TrendDirection
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class StudentTrendAnalyzerTest {

    private val today = LocalDate.of(2025, 5, 15)
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    @Test
    fun testWorkloadTrendIncreasing() {
        val currentWeekDate = today.minusDays(2).format(dateFormatter)
        val previousWeekDate = today.minusDays(10).format(dateFormatter)

        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Upcoming Exam",
                subject = "CS101",
                eventType = "Examination",
                dueDate = currentWeekDate,
                dueTimestamp = 1000L,
                estimatedPrepHours = 10.0f
            ),
            AcademicEventEntity(
                id = "2",
                title = "Past Assignment",
                subject = "CS101",
                eventType = "Assignment",
                dueDate = previousWeekDate,
                dueTimestamp = 500L,
                estimatedPrepHours = 2.0f
            )
        )

        val trends = StudentTrendAnalyzer.analyzeTrends(
            events = events,
            checkIns = emptyList(),
            today = today
        )

        assertEquals(TrendDirection.INCREASING, trends.workloadTrend.direction)
    }

    @Test
    fun testShuffledCheckInRecords_ProducesIdenticalTrendResult() {
        val currentCheckIns = (0..6).map { i ->
            WellbeingEntryEntity(
                date = today.minusDays(i.toLong()).format(dateFormatter),
                sleepHours = 5.0f,
                studyHours = 6.0f,
                stressLevel = 8,
                energyLevel = 4,
                breakMinutes = 20
            )
        }

        val previousCheckIns = (7..13).map { i ->
            WellbeingEntryEntity(
                date = today.minusDays(i.toLong()).format(dateFormatter),
                sleepHours = 8.0f,
                studyHours = 4.0f,
                stressLevel = 3,
                energyLevel = 8,
                breakMinutes = 45
            )
        }

        val sortedList = currentCheckIns + previousCheckIns
        val shuffledList = sortedList.shuffled()

        val trendsSorted = StudentTrendAnalyzer.analyzeTrends(events = emptyList(), checkIns = sortedList, today = today)
        val trendsShuffled = StudentTrendAnalyzer.analyzeTrends(events = emptyList(), checkIns = shuffledList, today = today)

        assertEquals(trendsSorted.sleepTrend.direction, trendsShuffled.sleepTrend.direction)
        assertEquals(trendsSorted.stressTrend.direction, trendsShuffled.stressTrend.direction)
        assertEquals(trendsSorted.sleepTrend.currentValue, trendsShuffled.sleepTrend.currentValue)
    }

    @Test
    fun testMissingCheckInDates_HandledWithoutZeroAveraging() {
        // Only 2 check-ins in current window (days 1 and 3)
        val checkIns = listOf(
            WellbeingEntryEntity(
                date = today.minusDays(1).format(dateFormatter),
                sleepHours = 8.0f,
                studyHours = 4.0f,
                stressLevel = 2,
                energyLevel = 8,
                breakMinutes = 30
            ),
            WellbeingEntryEntity(
                date = today.minusDays(3).format(dateFormatter),
                sleepHours = 8.0f,
                studyHours = 4.0f,
                stressLevel = 2,
                energyLevel = 8,
                breakMinutes = 30
            ),
            // 2 check-ins in previous window
            WellbeingEntryEntity(
                date = today.minusDays(8).format(dateFormatter),
                sleepHours = 8.0f,
                studyHours = 4.0f,
                stressLevel = 2,
                energyLevel = 8,
                breakMinutes = 30
            ),
            WellbeingEntryEntity(
                date = today.minusDays(10).format(dateFormatter),
                sleepHours = 8.0f,
                studyHours = 4.0f,
                stressLevel = 2,
                energyLevel = 8,
                breakMinutes = 30
            )
        )

        val trends = StudentTrendAnalyzer.analyzeTrends(events = emptyList(), checkIns = checkIns, today = today)

        // Missing days should not pull the sleep average down to 2.2f (8+8)/7
        assertEquals(8.0f, trends.sleepTrend.currentValue!!, 0.01f)
        assertEquals(TrendDirection.STABLE, trends.sleepTrend.direction)
    }

    @Test
    fun testEmptyComparisonPeriod_ReturnsInsufficientData() {
        // No events in previous period, only in current
        val events = listOf(
            AcademicEventEntity(
                id = "1",
                title = "Current Exam",
                subject = "CS101",
                eventType = "Examination",
                dueDate = today.minusDays(2).format(dateFormatter),
                dueTimestamp = 1000L,
                estimatedPrepHours = 10.0f
            )
        )

        val trends = StudentTrendAnalyzer.analyzeTrends(events = events, checkIns = emptyList(), today = today)

        assertEquals(TrendDirection.INSUFFICIENT_DATA, trends.sleepTrend.direction)
    }

    @Test
    fun testInsufficientHistoricalRecords() {
        val trends = StudentTrendAnalyzer.analyzeTrends(
            events = emptyList(),
            checkIns = emptyList(),
            today = today
        )

        assertEquals(TrendDirection.INSUFFICIENT_DATA, trends.sleepTrend.direction)
        assertEquals(TrendDirection.INSUFFICIENT_DATA, trends.stressTrend.direction)
    }
}
