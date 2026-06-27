package com.snake.engine

import com.snake.domain.model.Difficulty
import com.snake.domain.model.GenerationProfile
import com.snake.domain.model.SnakeLevel

object SnakeGenerator {

    fun generate(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        generationProfile: GenerationProfile = GenerationProfile()
    ): SnakeLevel = generate(seed, levelNumber, difficulty)

    fun generate(seed: Long, levelNumber: Int, difficulty: Difficulty): SnakeLevel {
        val targetScore = targetFor(difficulty, levelNumber)
        val surviveSeconds = surviveFor(difficulty, levelNumber)
        return SnakeLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            gridSize = SnakeLevel.DEFAULT_GRID,
            targetScore = targetScore,
            surviveSeconds = surviveSeconds,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    fun generateForChallenge(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty
    ): SnakeLevel = generate(seed, levelNumber, difficulty)

    fun seedFromLevelNumber(levelNumber: Int, difficulty: Difficulty): Long {
        val difficultyOffset = difficulty.ordinal * 100_000L
        return levelNumber.toLong() * 9973L + difficultyOffset + 42L
    }

    fun formatShareText(seed: Long, levelNumber: Int, difficulty: Difficulty): String =
        "Classic Snake\nSeed: $seed\nLevel: $levelNumber\nDifficulty: ${difficulty.name}"

    private fun targetFor(difficulty: Difficulty, levelNumber: Int): Int {
        val base = when (difficulty) {
            Difficulty.BEGINNER -> 6
            Difficulty.EASY -> 8
            Difficulty.MEDIUM -> 12
            Difficulty.HARD -> 16
            Difficulty.EXPERT -> 20
            Difficulty.MASTER -> 25
            Difficulty.ENDLESS -> 999
        }
        return base + (levelNumber - 1).coerceAtLeast(0)
    }

    private fun surviveFor(difficulty: Difficulty, levelNumber: Int): Int? =
        when (difficulty) {
            Difficulty.BEGINNER -> 30
            Difficulty.EASY -> if (levelNumber % 2 == 0) 45 else null
            Difficulty.MEDIUM -> if (levelNumber % 3 == 0) 60 else null
            else -> null
        }
}
