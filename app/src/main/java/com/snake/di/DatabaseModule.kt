package com.snake.di

import android.content.Context
import androidx.room.Room
import com.snake.data.local.database.SnakeDatabase
import com.snake.data.local.database.dao.AchievementDao
import com.snake.data.local.database.dao.ChallengeDao
import com.snake.data.local.database.dao.EconomyDao
import com.snake.data.local.database.dao.GameDao
import com.snake.data.local.database.dao.ProfileDao
import com.snake.data.local.database.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SnakeDatabase =
        Room.databaseBuilder(context, SnakeDatabase::class.java, "snake.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: SnakeDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: SnakeDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: SnakeDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: SnakeDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: SnakeDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: SnakeDatabase): ProfileDao = db.profileDao()
}
