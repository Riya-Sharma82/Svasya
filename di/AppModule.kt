package com.svasya.di

import android.content.Context
import androidx.room.Room
import com.svasya.data.local.dao.*
import com.svasya.data.repository.*
import com.svasya.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// ── Room database ─────────────────────────────────────────────────────────
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): SvasyaDatabase =
        Room.databaseBuilder(ctx, SvasyaDatabase::class.java, "svasya.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideHealthDao(db: SvasyaDatabase): HealthDao = db.healthDao()
    @Provides fun provideMoodDao(db: SvasyaDatabase): MoodDao     = db.moodDao()
    @Provides fun provideAiDao(db: SvasyaDatabase): AiInsightDao  = db.aiInsightDao()
}

// ── Repository bindings ───────────────────────────────────────────────────
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindHealthRepo(impl: HealthRepositoryImpl): HealthRepository

    @Binds @Singleton
    abstract fun bindMoodRepo(impl: MoodRepositoryImpl): MoodRepository

    @Binds @Singleton
    abstract fun bindAiRepo(impl: AiRepositoryImpl): AiRepository

    // TODO: replace stub with KtorAiRemoteDataSource once Supabase is configured
    @Binds @Singleton
    abstract fun bindAiRemote(impl: StubAiRemoteDataSource): AiRemoteDataSource
}

// ── Stub AI remote (swap for real Ktor impl) ──────────────────────────────
class StubAiRemoteDataSource @Inject constructor() : AiRemoteDataSource {
    override suspend fun fetchDailyInsight(userId: String) = com.svasya.domain.model.AiInsight(
        text      = "Your stress was lower yesterday — keep it up!",
        cachedAt  = System.currentTimeMillis(),
    )
}
