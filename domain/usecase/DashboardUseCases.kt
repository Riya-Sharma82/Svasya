package com.svasya.domain.usecase

import com.svasya.domain.model.*
import com.svasya.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * Aggregates all data the Dashboard screen needs into one [DashboardState] flow.
 */
class GetDashboardDataUseCase @Inject constructor(
    private val healthRepo: HealthRepository,
    private val moodRepo: MoodRepository,
    private val medRepo: MedRepository,
) {
    operator fun invoke(): Flow<DashboardState> =
        combine(
            healthRepo.observeTodayHealth(),
            moodRepo.observeTodayMood(),
            medRepo.observeTodayMedSummary(),
        ) { health, mood, meds ->
            DashboardState(
                health = health,
                mood = mood,
                meds = meds,
            )
        }
}

class SaveMoodUseCase @Inject constructor(
    private val moodRepo: MoodRepository,
) {
    suspend operator fun invoke(level: Int) =
        moodRepo.saveMood(MoodEntry(level = level))
}

class GetAiInsightUseCase @Inject constructor(
    private val aiRepo: AiRepository,
) {
    suspend operator fun invoke(userId: String): AiInsight =
        aiRepo.getDailyInsight(userId)
}

/** Flat UI-state consumed by the ViewModel */
data class DashboardState(
    val health: HealthData,
    val mood: MoodEntry?,
    val meds: MedSummary,
)
