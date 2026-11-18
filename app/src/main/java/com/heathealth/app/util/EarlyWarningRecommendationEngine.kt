package com.heathealth.app.util

object EarlyWarningRecommendationEngine {

    fun generateRecommendations(
        factors: List<String>,
        workloadTrend: MetricTrend?,
        sleepTrend: MetricTrend?,
        stressTrend: MetricTrend?,
        energyTrend: MetricTrend?
    ): List<String> {
        val recommendations = mutableListOf<String>()

        val factorsLower = factors.map { it.lowercase() }

        // Workload Recommendations
        if (workloadTrend?.direction == TrendDirection.INCREASING || factorsLower.any { "workload" in it || "deadline" in it || "prep" in it }) {
            recommendations.add("Break major assignments into 30-minute daily preparation chunks")
            recommendations.add("Prioritize nearest examination and high-impact deadlines first")
            recommendations.add("Review target study capacity and reallocate preparation to lighter days")
        }

        // Sleep Recommendations
        if (sleepTrend?.direction == TrendDirection.DECREASING || factorsLower.any { "sleep" in it || "rest" in it }) {
            recommendations.add("Aim for a consistent 7-8 hour nightly sleep routine before major exams")
            recommendations.add("Avoid late-night cramming sessions that compromise cognitive memory retention")
            recommendations.add("Schedule short 20-minute power rest periods during heavy study days")
        }

        // Stress Recommendations
        if (stressTrend?.direction == TrendDirection.INCREASING || factorsLower.any { "stress" in it }) {
            recommendations.add("Incorporate structured 10-minute rest breaks for every 50 minutes of study")
            recommendations.add("Reach out to campus peer study groups or academic guidance counselors")
            recommendations.add("Practice brief relaxation exercises or light campus walks during study breaks")
        }

        // Energy Recommendations
        if (energyTrend?.direction == TrendDirection.DECREASING || factorsLower.any { "energy" in it || "fatigue" in it }) {
            recommendations.add("Maintain regular fluid and water intake to prevent fatigue during study")
            recommendations.add("Study in well-ventilated or air-conditioned campus library spaces")
            recommendations.add("Ensure adequate meal times and hydration before intensive study periods")
        }

        // Default fallbacks if specific indicators not triggered
        if (recommendations.isEmpty()) {
            recommendations.add("Maintain balanced daily study scheduling with regular rest intervals")
            recommendations.add("Keep up with daily voluntary check-ins to monitor well-being trends")
        }

        return recommendations.distinct()
    }
}
