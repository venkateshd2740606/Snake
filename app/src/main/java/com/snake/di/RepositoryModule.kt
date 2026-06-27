package com.snake.di

import com.snake.data.repository.ChallengeRepositoryImpl
import com.snake.data.repository.GameRepositoryImpl
import com.snake.data.repository.PreferencesRepositoryImpl
import com.snake.data.repository.ProgressionRepositoryImpl
import com.snake.domain.repository.ChallengeRepository
import com.snake.domain.repository.GameRepository
import com.snake.domain.repository.PreferencesRepository
import com.snake.domain.repository.ProgressionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository
    @Binds @Singleton abstract fun bindChallengeRepository(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds @Singleton abstract fun bindProgressionRepository(impl: ProgressionRepositoryImpl): ProgressionRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
