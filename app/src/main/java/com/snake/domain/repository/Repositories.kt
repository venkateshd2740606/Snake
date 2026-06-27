package com.snake.domain.repository

import com.snake.domain.model.Achievement
import com.snake.domain.model.ChallengeRecord
import com.snake.domain.model.ChallengeType
import com.snake.domain.model.SnakeGame
import com.snake.domain.model.SnakeLevel
import com.snake.domain.model.Difficulty
import com.snake.domain.model.EconomyState
import com.snake.domain.model.PuzzleProfile
import com.snake.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): SnakeGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): SnakeGame
    suspend fun createTutorialGame(tutorialIndex: Int): SnakeGame?
    suspend fun createEndlessGame(wave: Int): SnakeGame
    suspend fun saveGame(game: SnakeGame): Long
    suspend fun getGame(gameId: Long): SnakeGame?
    suspend fun getInProgressGame(): SnakeGame?
    fun observeInProgressGame(): Flow<SnakeGame?>
    suspend fun completeGame(game: SnakeGame): SnakeGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): SnakeLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): SnakeGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: SnakeGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: SnakeGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.snake.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.snake.domain.model.UserPreferences) -> com.snake.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
