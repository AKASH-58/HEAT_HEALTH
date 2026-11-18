package com.heathealth.app.data.model

enum class InterventionPriority {
    LOW,
    MEDIUM,
    HIGH
}

enum class InterventionStatus {
    ACTIVE,
    COMPLETED,
    DISMISSED,
    SUPERSEDED
}

enum class InterventionCategory(val displayName: String) {
    ACADEMIC_PLANNING("Academic Planning"),
    SLEEP_RECOVERY("Sleep & Recovery"),
    STRESS_MANAGEMENT("Stress Management"),
    ENERGY_MANAGEMENT("Energy Management"),
    GENERAL_WELLBEING("General Well-being")
}

data class PersonalizedIntervention(
    val id: String,
    val title: String,
    val description: String,
    val category: InterventionCategory,
    val priority: InterventionPriority,
    val reason: String,
    val recommendedAction: String,
    val estimatedDurationMinutes: Int,
    val relatedAcademicEventIds: List<String>,
    val createdAt: Long = System.currentTimeMillis(),
    val status: InterventionStatus = InterventionStatus.ACTIVE,
    val completedAt: Long? = null,
    val fingerprint: String
)
