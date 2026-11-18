package com.heathealth.app.data.repository

import com.heathealth.app.data.local.dao.EarlyWarningDao
import com.heathealth.app.data.local.entity.EarlyWarningEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

data class EarlyWarning(
    val id: String,
    val category: String,
    val riskLevel: String, // LOW, MODERATE, HIGH, INSUFFICIENT_DATA
    val riskScore: Int, // 0 - 100
    val title: String,
    val explanation: String,
    val contributingFactors: List<String>,
    val recommendations: List<String>,
    val createdAt: Long,
    val acknowledged: Boolean,
    val acknowledgedAt: Long?,
    val fingerprint: String
)

class EarlyWarningRepository(
    private val earlyWarningDao: EarlyWarningDao
) {

    private val saveMutex = Mutex()

    val allWarningsFlow: Flow<List<EarlyWarningEntity>> = earlyWarningDao.getAllWarningsFlow()
    val activeWarningsFlow: Flow<List<EarlyWarningEntity>> = earlyWarningDao.getActiveWarningsFlow()

    suspend fun getActiveWarningsSync(): List<EarlyWarning> {
        return earlyWarningDao.getActiveWarningsSync().map { it.toDomainModel() }
    }

    suspend fun getAllWarningsSync(): List<EarlyWarning> {
        return earlyWarningDao.getAllWarningsSync().map { it.toDomainModel() }
    }

    suspend fun getWarningById(id: String): EarlyWarning? {
        return earlyWarningDao.getWarningById(id)?.toDomainModel()
    }

    suspend fun acknowledgeWarning(id: String): Boolean {
        return earlyWarningDao.acknowledgeWarning(id) > 0
    }

    suspend fun saveWarning(
        category: String,
        riskLevel: String,
        riskScore: Int,
        title: String,
        explanation: String,
        contributingFactors: List<String>,
        recommendations: List<String>,
        fingerprint: String
    ): String? = saveMutex.withLock {
        // Strict Fingerprint Deduplication Check:
        // If ANY warning with this exact fingerprint already exists in history (acknowledged or active),
        // return existing ID and NEVER recreate a duplicate.
        val existing = earlyWarningDao.getWarningByFingerprint(fingerprint)
        if (existing != null) {
            return existing.id
        }

        val id = UUID.randomUUID().toString()
        val entity = EarlyWarningEntity(
            id = id,
            category = category,
            riskLevel = riskLevel,
            riskScore = riskScore,
            title = title,
            explanation = explanation,
            contributingFactorsJson = contributingFactors.joinToString("|||"),
            recommendationsJson = recommendations.joinToString("|||"),
            createdAt = System.currentTimeMillis(),
            acknowledged = false,
            acknowledgedAt = null,
            fingerprint = fingerprint
        )

        val insertedRow = earlyWarningDao.insertWarning(entity)
        return if (insertedRow >= 0) id else null
    }

    companion object {
        fun EarlyWarningEntity.toDomainModel(): EarlyWarning {
            val factors = if (contributingFactorsJson.isBlank()) emptyList() else contributingFactorsJson.split("|||")
            val recs = if (recommendationsJson.isBlank()) emptyList() else recommendationsJson.split("|||")
            return EarlyWarning(
                id = id,
                category = category,
                riskLevel = riskLevel,
                riskScore = riskScore,
                title = title,
                explanation = explanation,
                contributingFactors = factors,
                recommendations = recs,
                createdAt = createdAt,
                acknowledged = acknowledged,
                acknowledgedAt = acknowledgedAt,
                fingerprint = fingerprint
            )
        }
    }
}
