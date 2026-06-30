package com.svasya.domain.repository

import com.svasya.domain.model.*
import kotlinx.coroutines.flow.Flow

interface HealthRepository {
    /** Live steps + sleep + heart-rate from Google Fit / Room cache */
    fun observeTodayHealth(): Flow<HealthData>
}

interface MoodRepository {
    fun observeTodayMood(): Flow<MoodEntry?>
    suspend fun saveMood(entry: MoodEntry)
}

interface MedRepository {
    fun observeTodayMedSummary(): Flow<MedSummary>
}

interface AiRepository {
    /**
     * Returns cached insight if < 6 h old, otherwise calls
     * the Supabase Edge Function AI proxy and caches the result.
     */
    suspend fun getDailyInsight(userId: String): AiInsight
}
