package com.svasya.domain.model

data class HealthData(
    val steps: Int,
    val stepsGoal: Int,
    val sleepHours: Int,
    val sleepMinutes: Int,
    val heartRateBpm: Int,
    val weeklySteps: List<DaySteps>,
)

data class DaySteps(
    val dayLabel: String,   // "M", "T", "W" …
    val steps: Int,
)

data class MoodEntry(
    val level: Int,         // 0–4  (😞 → 😁)
    val timestamp: Long = System.currentTimeMillis(),
)

data class MedSummary(
    val takenToday: Int,
    val totalToday: Int,
)

data class AiInsight(
    val text: String,
    val cachedAt: Long,
)
