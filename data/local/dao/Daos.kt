package com.svasya.data.local.dao

import androidx.room.*
import com.svasya.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {
    @Query("SELECT * FROM health_snapshots WHERE date = :date LIMIT 1")
    fun observeHealth(date: String): Flow<HealthSnapshotEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHealth(entity: HealthSnapshotEntity)

    @Query("SELECT * FROM weekly_steps WHERE date >= :weekStart ORDER BY date ASC")
    fun observeWeeklySteps(weekStart: String): Flow<List<WeeklyStepsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklySteps(rows: List<WeeklyStepsEntity>)
}

@Dao
interface MoodDao {
    /** Latest mood for today */
    @Query("""
        SELECT * FROM mood_log
        WHERE timestamp >= :startOfDay
        ORDER BY timestamp DESC
        LIMIT 1
    """)
    fun observeTodayMood(startOfDay: Long): Flow<MoodEntity?>

    @Insert
    suspend fun insertMood(entity: MoodEntity)
}

@Dao
interface AiInsightDao {
    @Query("SELECT * FROM ai_insight_cache WHERE userId = :userId LIMIT 1")
    suspend fun getInsight(userId: String): AiInsightEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInsight(entity: AiInsightEntity)
}
