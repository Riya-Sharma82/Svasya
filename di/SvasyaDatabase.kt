package com.svasya.di

import androidx.room.Database
import androidx.room.RoomDatabase
import com.svasya.data.local.dao.*
import com.svasya.data.local.entity.*

@Database(
    entities = [
        HealthSnapshotEntity::class,
        WeeklyStepsEntity::class,
        MoodEntity::class,
        AiInsightEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class SvasyaDatabase : RoomDatabase() {
    abstract fun healthDao(): HealthDao
    abstract fun moodDao(): MoodDao
    abstract fun aiInsightDao(): AiInsightDao
}
