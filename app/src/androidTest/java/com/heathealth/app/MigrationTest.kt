package com.heathealth.app

import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.heathealth.app.data.local.HeatHealthDatabase
import com.heathealth.app.data.local.entity.EarlyWarningEntity
import com.heathealth.app.data.local.entity.InterventionEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val dbName = "test_migration_v5_v6_v7_complete.db"

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase(dbName)
    }

    @After
    fun tearDown() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase(dbName)
    }

    @Test
    fun testMigration6To7_PreservesAllExistingRecordsAndCreatesInterventionsTableAndIndexes() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // Step 1: Create a database with Version 6 schema
        val openHelper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(6) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS student_profile (id INTEGER NOT NULL PRIMARY KEY, nickname TEXT NOT NULL, activityType TEXT NOT NULL, preferredLanguage TEXT NOT NULL, hydrationTargetMl INTEGER NOT NULL, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS water_intake (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, amountMl INTEGER NOT NULL, note TEXT, timestamp INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS heat_risk_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, locationLabel TEXT NOT NULL, riskLevel TEXT NOT NULL, heatIndex REAL NOT NULL, temperature REAL NOT NULL, humidity REAL NOT NULL, factors TEXT NOT NULL, timestamp INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS alert_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, riskLevel TEXT NOT NULL, triggerSource TEXT NOT NULL, timestamp INTEGER NOT NULL, isoTimestamp TEXT NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS campus_facilities (id TEXT NOT NULL PRIMARY KEY, collegeId TEXT NOT NULL DEFAULT 'col_iisc', name TEXT NOT NULL, category TEXT NOT NULL, description TEXT NOT NULL, latitude REAL, longitude REAL, buildingLocation TEXT NOT NULL, openingHours TEXT, accessibilityInfo TEXT, status TEXT NOT NULL DEFAULT 'Operational', isVerified INTEGER NOT NULL, lastVerifiedTimestamp TEXT NOT NULL, createdBy TEXT NOT NULL DEFAULT 'Campus Member', updatedBy TEXT NOT NULL DEFAULT 'Campus Member', updatedTimestamp TEXT NOT NULL DEFAULT '', contactInfo TEXT)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS colleges (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, city TEXT NOT NULL, address TEXT NOT NULL, latitude REAL NOT NULL, longitude REAL NOT NULL, isVerified INTEGER NOT NULL, dataSource TEXT NOT NULL, createdAt TEXT NOT NULL, updatedAt TEXT NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS academic_events (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, subject TEXT NOT NULL, eventType TEXT NOT NULL, description TEXT, dueDate TEXT NOT NULL, dueTime TEXT, dueTimestamp INTEGER NOT NULL, estimatedPrepHours REAL NOT NULL, priority TEXT NOT NULL, isCompleted INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS idx_academic_events_dueTimestamp ON academic_events (dueTimestamp)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS idx_academic_events_dueDate ON academic_events (dueDate)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS idx_academic_events_isCompleted ON academic_events (isCompleted)")

                        db.execSQL("CREATE TABLE IF NOT EXISTS wellbeing_entries (date TEXT NOT NULL PRIMARY KEY, sleepHours REAL NOT NULL, studyHours REAL NOT NULL, stressLevel INTEGER NOT NULL, energyLevel INTEGER NOT NULL, breakMinutes INTEGER NOT NULL, personalNotes TEXT, timestamp INTEGER NOT NULL)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS idx_wellbeing_entries_date ON wellbeing_entries (date)")

                        db.execSQL("CREATE TABLE IF NOT EXISTS early_warnings (id TEXT NOT NULL PRIMARY KEY, category TEXT NOT NULL, riskLevel TEXT NOT NULL, riskScore INTEGER NOT NULL, title TEXT NOT NULL, explanation TEXT NOT NULL, contributingFactorsJson TEXT NOT NULL, recommendationsJson TEXT NOT NULL, createdAt INTEGER NOT NULL, acknowledged INTEGER NOT NULL, acknowledgedAt INTEGER, fingerprint TEXT NOT NULL)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS idx_early_warnings_riskLevel ON early_warnings (riskLevel)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS idx_early_warnings_acknowledged ON early_warnings (acknowledged)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS idx_early_warnings_fingerprint ON early_warnings (fingerprint)")
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
        )

        val v6Db = openHelper.writableDatabase

        // Step 2: Insert representative v6 data
        v6Db.execSQL("INSERT INTO academic_events (id, title, subject, eventType, description, dueDate, dueTime, dueTimestamp, estimatedPrepHours, priority, isCompleted, createdAt) VALUES ('evt_v6_1', 'CS Exam', 'CS101', 'Examination', 'Prep', '2025-05-20', '09:00', 1747735200000, 6.5, 'High', 0, 1000)")
        v6Db.execSQL("INSERT INTO wellbeing_entries (date, sleepHours, studyHours, stressLevel, energyLevel, breakMinutes, personalNotes, timestamp) VALUES ('2025-05-10', 7.0, 4.5, 4, 7, 30, 'V6 Note', 1000)")
        v6Db.execSQL("INSERT INTO early_warnings (id, category, riskLevel, riskScore, title, explanation, contributingFactorsJson, recommendationsJson, createdAt, acknowledged, fingerprint) VALUES ('warn_v6_1', 'Academic', 'HIGH', 80, 'High Warning', 'Expl', 'Factor 1', 'Rec 1', 1000, 0, 'fp_v6')")

        v6Db.close()

        // Step 3: Open database with Room applying MIGRATION_6_7
        val migratedDb = Room.databaseBuilder(context, HeatHealthDatabase::class.java, dbName)
            .addMigrations(
                HeatHealthDatabase.MIGRATION_2_3,
                HeatHealthDatabase.MIGRATION_3_4,
                HeatHealthDatabase.MIGRATION_4_5,
                HeatHealthDatabase.MIGRATION_5_6,
                HeatHealthDatabase.MIGRATION_6_7
            )
            .build()

        // Step 4: Verify original records remain unchanged
        val event = migratedDb.academicEventDao().getEventById("evt_v6_1")
        assertNotNull(event)
        assertEquals("CS Exam", event?.title)

        val entry = migratedDb.wellbeingEntryDao().getEntryForDate("2025-05-10")
        assertNotNull(entry)
        assertEquals(7.0f, entry?.sleepHours)

        val warning = migratedDb.earlyWarningDao().getWarningById("warn_v6_1")
        assertNotNull(warning)
        assertEquals("High Warning", warning?.title)

        // Step 5: Verify new interventions table and indexes
        val cursor = migratedDb.openHelper.readableDatabase.query("PRAGMA index_list('interventions')")
        val indexNames = mutableListOf<String>()
        while (cursor.moveToNext()) {
            val nameIndex = cursor.getColumnIndex("name")
            if (nameIndex >= 0) {
                indexNames.add(cursor.getString(nameIndex))
            }
        }
        cursor.close()

        assertTrue(indexNames.contains("idx_interventions_status"))
        assertTrue(indexNames.contains("idx_interventions_priority"))
        assertTrue(indexNames.contains("idx_interventions_fingerprint"))
        assertTrue(indexNames.contains("idx_interventions_category"))

        // Step 6: Verify InterventionDao operations post-migration
        val intervention = InterventionEntity(
            id = "int_v7_1",
            title = "Study Block",
            description = "Pomodoro block",
            category = "ACADEMIC_PLANNING",
            priority = "HIGH",
            reason = "High workload",
            recommendedAction = "Study 50m",
            estimatedDurationMinutes = 50,
            relatedAcademicEventIdsJson = "evt_v6_1",
            createdAt = System.currentTimeMillis(),
            status = "ACTIVE",
            completedAt = null,
            fingerprint = "fp_v7_1"
        )

        val rowId = migratedDb.interventionDao().insertIntervention(intervention)
        assertTrue(rowId >= 0)

        val retrieved = migratedDb.interventionDao().getInterventionById("int_v7_1")
        assertNotNull(retrieved)
        assertEquals("Study Block", retrieved?.title)

        migratedDb.close()
    }
}
