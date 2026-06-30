package com.svasya.data.local.entity

import androidx.room.*

// ── Health snapshot (synced from Google Fit every 15 min) ─────────────────
@Entity(tableName = "health_snapshots")
data class HealthSnapshotEntity(
    @PrimaryKey val date: String,          // "yyyy-MM-dd"
    val steps: Int,
    val stepsGoal: Int,
    val sleepHours: Int,
    val sleepMinutes: Int,
    val heartRateBpm: Int,
)

// ── One row per day of the current week ───────────────────────────────────
@Entity(tableName = "weekly_steps", primaryKeys = ["date", "dayLabel"])
data class WeeklyStepsEntity(
    val date: String,
    val dayLabel: String,
    val steps: Int,
)

// ── Mood log ──────────────────────────────────────────────────────────────
@Entity(tableName = "mood_log")
data class MoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val level: Int,            // 0–4
    val timestamp: Long,
)

// ── AI insight cache ──────────────────────────────────────────────────────
@Entity(tableName = "ai_insight_cache")
data class AiInsightEntity(
    @PrimaryKey val userId: String,
    val text: String,
    val cachedAt: Long,
)
