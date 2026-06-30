package com.svasya.data.repository

import com.svasya.data.local.dao.*
import com.svasya.data.local.entity.*
import com.svasya.domain.model.*
import com.svasya.domain.repository.*
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

// ── HealthRepositoryImpl ──────────────────────────────────────────────────
class HealthRepositoryImpl @Inject constructor(
    private val dao: HealthDao,
) : HealthRepository {

    override fun observeTodayHealth(): Flow<HealthData> {
        val today     = todayStr()
        val weekStart = weekStartStr()

        return combine(
            dao.observeHealth(today),
            dao.observeWeeklySteps(weekStart),
        ) { snapshot, weeklyRows ->
            HealthData(
                steps        = snapshot?.steps        ?: 0,
                stepsGoal    = snapshot?.stepsGoal    ?: 10_000,
                sleepHours   = snapshot?.sleepHours   ?: 0,
                sleepMinutes = snapshot?.sleepMinutes ?: 0,
                heartRateBpm = snapshot?.heartRateBpm ?: 0,
                weeklySteps  = weeklyRows.map { DaySteps(it.dayLabel, it.steps) },
            )
        }
    }

    private fun todayStr() =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    private fun weekStartStr(): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
    }
}

// ── MoodRepositoryImpl ────────────────────────────────────────────────────
class MoodRepositoryImpl @Inject constructor(
    private val dao: MoodDao,
) : MoodRepository {

    override fun observeTodayMood(): Flow<MoodEntry?> {
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0);      set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        return dao.observeTodayMood(startOfDay).map { entity ->
            entity?.let { MoodEntry(level = it.level, timestamp = it.timestamp) }
        }
    }

    override suspend fun saveMood(entry: MoodEntry) {
        dao.insertMood(MoodEntity(level = entry.level, timestamp = entry.timestamp))
    }
}

// ── AiRepositoryImpl ──────────────────────────────────────────────────────
class AiRepositoryImpl @Inject constructor(
    private val dao: AiInsightDao,
    private val remote: AiRemoteDataSource,
) : AiRepository {

    private val cacheTtlMs = 6 * 60 * 60 * 1_000L  // 6 hours

    override suspend fun getDailyInsight(userId: String): AiInsight {
        val cached = dao.getInsight(userId)
        if (cached != null && System.currentTimeMillis() - cached.cachedAt < cacheTtlMs) {
            return AiInsight(cached.text, cached.cachedAt)
        }

        // Cache miss → call Edge Function AI proxy
        val fresh = remote.fetchDailyInsight(userId)
        dao.upsertInsight(
            AiInsightEntity(userId = userId, text = fresh.text, cachedAt = fresh.cachedAt)
        )
        return fresh
    }
}

// ── Remote data source stub (implement with Ktor/Retrofit + Supabase) ─────
interface AiRemoteDataSource {
    suspend fun fetchDailyInsight(userId: String): AiInsight
}
