package com.heathealth.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.heathealth.app.data.local.dao.AcademicEventDao
import com.heathealth.app.data.local.dao.AlertLogDao
import com.heathealth.app.data.local.dao.CampusFacilityDao
import com.heathealth.app.data.local.dao.CollegeDao
import com.heathealth.app.data.local.dao.EarlyWarningDao
import com.heathealth.app.data.local.dao.FacilityEditLogDao
import com.heathealth.app.data.local.dao.HeatRiskLogDao
import com.heathealth.app.data.local.dao.InterventionDao
import com.heathealth.app.data.local.dao.StudentProfileDao
import com.heathealth.app.data.local.dao.WaterIntakeDao
import com.heathealth.app.data.local.dao.WellbeingEntryDao
import com.heathealth.app.data.local.entity.AcademicEventEntity
import com.heathealth.app.data.local.entity.AlertLogEntity
import com.heathealth.app.data.local.entity.CampusFacilityEntity
import com.heathealth.app.data.local.entity.CollegeEntity
import com.heathealth.app.data.local.entity.EarlyWarningEntity
import com.heathealth.app.data.local.entity.FacilityEditLogEntity
import com.heathealth.app.data.local.entity.HeatRiskLogEntity
import com.heathealth.app.data.local.entity.InterventionEntity
import com.heathealth.app.data.local.entity.StudentProfileEntity
import com.heathealth.app.data.local.entity.WaterIntakeEntity
import com.heathealth.app.data.local.entity.WellbeingEntryEntity

@Database(
    entities = [
        StudentProfileEntity::class,
        WaterIntakeEntity::class,
        HeatRiskLogEntity::class,
        AlertLogEntity::class,
        CampusFacilityEntity::class,
        CollegeEntity::class,
        AcademicEventEntity::class,
        WellbeingEntryEntity::class,
        EarlyWarningEntity::class,
        InterventionEntity::class,
        FacilityEditLogEntity::class
    ],
    version = 9,
    exportSchema = false
)
abstract class HeatHealthDatabase : RoomDatabase() {

    abstract fun studentProfileDao(): StudentProfileDao
    abstract fun waterIntakeDao(): WaterIntakeDao
    abstract fun heatRiskLogDao(): HeatRiskLogDao
    abstract fun alertLogDao(): AlertLogDao
    abstract fun campusFacilityDao(): CampusFacilityDao
    abstract fun collegeDao(): CollegeDao
    abstract fun academicEventDao(): AcademicEventDao
    abstract fun wellbeingEntryDao(): WellbeingEntryDao
    abstract fun earlyWarningDao(): EarlyWarningDao
    abstract fun interventionDao(): InterventionDao
    abstract fun facilityEditLogDao(): FacilityEditLogDao

    companion object {
        @Volatile
        private var INSTANCE: HeatHealthDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS heat_risk_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        locationLabel TEXT NOT NULL,
                        riskLevel TEXT NOT NULL,
                        heatIndex REAL NOT NULL,
                        temperature REAL NOT NULL,
                        humidity REAL NOT NULL,
                        factors TEXT NOT NULL,
                        timestamp INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS alert_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        riskLevel TEXT NOT NULL,
                        triggerSource TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        isoTimestamp TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS campus_facilities (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        category TEXT NOT NULL,
                        description TEXT NOT NULL,
                        latitude REAL,
                        longitude REAL,
                        buildingLocation TEXT NOT NULL,
                        openingHours TEXT,
                        accessibilityInfo TEXT,
                        isVerified INTEGER NOT NULL,
                        lastVerifiedTimestamp TEXT NOT NULL,
                        contactInfo TEXT
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS colleges (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        city TEXT NOT NULL,
                        address TEXT NOT NULL,
                        latitude REAL NOT NULL,
                        longitude REAL NOT NULL,
                        isVerified INTEGER NOT NULL,
                        dataSource TEXT NOT NULL,
                        createdAt TEXT NOT NULL,
                        updatedAt TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("ALTER TABLE campus_facilities ADD COLUMN collegeId TEXT NOT NULL DEFAULT 'col_iisc'")
                db.execSQL("ALTER TABLE campus_facilities ADD COLUMN status TEXT NOT NULL DEFAULT 'Operational'")
                db.execSQL("ALTER TABLE campus_facilities ADD COLUMN createdBy TEXT NOT NULL DEFAULT 'Campus Member'")
                db.execSQL("ALTER TABLE campus_facilities ADD COLUMN updatedBy TEXT NOT NULL DEFAULT 'Campus Member'")
                db.execSQL("ALTER TABLE campus_facilities ADD COLUMN updatedTimestamp TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS academic_events (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        subject TEXT NOT NULL,
                        eventType TEXT NOT NULL,
                        description TEXT,
                        dueDate TEXT NOT NULL,
                        dueTime TEXT,
                        dueTimestamp INTEGER NOT NULL,
                        estimatedPrepHours REAL NOT NULL,
                        priority TEXT NOT NULL,
                        isCompleted INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_academic_events_dueTimestamp ON academic_events (dueTimestamp)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_academic_events_dueDate ON academic_events (dueDate)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_academic_events_isCompleted ON academic_events (isCompleted)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS wellbeing_entries (
                        date TEXT NOT NULL PRIMARY KEY,
                        sleepHours REAL NOT NULL,
                        studyHours REAL NOT NULL,
                        stressLevel INTEGER NOT NULL,
                        energyLevel INTEGER NOT NULL,
                        breakMinutes INTEGER NOT NULL,
                        personalNotes TEXT,
                        timestamp INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_wellbeing_entries_date ON wellbeing_entries (date)")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS early_warnings (
                        id TEXT NOT NULL PRIMARY KEY,
                        category TEXT NOT NULL,
                        riskLevel TEXT NOT NULL,
                        riskScore INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        explanation TEXT NOT NULL,
                        contributingFactorsJson TEXT NOT NULL,
                        recommendationsJson TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        acknowledged INTEGER NOT NULL,
                        acknowledgedAt INTEGER,
                        fingerprint TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_early_warnings_riskLevel ON early_warnings (riskLevel)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_early_warnings_acknowledged ON early_warnings (acknowledged)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_early_warnings_fingerprint ON early_warnings (fingerprint)")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS interventions (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        category TEXT NOT NULL,
                        priority TEXT NOT NULL,
                        reason TEXT NOT NULL,
                        recommendedAction TEXT NOT NULL,
                        estimatedDurationMinutes INTEGER NOT NULL,
                        relatedAcademicEventIdsJson TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        completedAt INTEGER,
                        fingerprint TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_interventions_status ON interventions (status)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_interventions_priority ON interventions (priority)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_interventions_fingerprint ON interventions (fingerprint)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_interventions_category ON interventions (category)")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE campus_facilities ADD COLUMN buildingName TEXT NOT NULL DEFAULT 'Main Academic Block'")
                db.execSQL("ALTER TABLE campus_facilities ADD COLUMN blockWing TEXT")
                db.execSQL("ALTER TABLE campus_facilities ADD COLUMN floorNumber TEXT NOT NULL DEFAULT 'Ground Floor'")
                db.execSQL("ALTER TABLE campus_facilities ADD COLUMN roomNumber TEXT")
                db.execSQL("ALTER TABLE campus_facilities ADD COLUMN nearbyLandmark TEXT")
                db.execSQL("ALTER TABLE campus_facilities ADD COLUMN detailedDirections TEXT")
                db.execSQL("ALTER TABLE campus_facilities ADD COLUMN verificationStatus TEXT NOT NULL DEFAULT 'VERIFIED'")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS facility_edit_logs (
                        id TEXT NOT NULL PRIMARY KEY,
                        facilityId TEXT NOT NULL,
                        studentName TEXT NOT NULL,
                        changedFields TEXT NOT NULL,
                        summary TEXT NOT NULL,
                        timestamp TEXT NOT NULL,
                        isoTimestamp TEXT NOT NULL,
                        previousStateJson TEXT,
                        updatedStateJson TEXT
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): HeatHealthDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HeatHealthDatabase::class.java,
                    "heat_health_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9
                    )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
