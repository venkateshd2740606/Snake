package com.snake.engine

import com.snake.domain.model.Difficulty
import com.snake.domain.model.SnakeLevel

object TutorialLevels {

    val all: List<SnakeLevel> = listOf(
        level1Basics(),
        level2Grow(),
        level3Survive(),
        level4Score(),
        level5Challenge()
    )

    fun getTutorialLevel(index: Int): SnakeLevel? = all.getOrNull(index)

    private fun level1Basics() = SnakeLevel(
        seed = 101L,
        levelNumber = 1,
        difficulty = Difficulty.BEGINNER,
        isTutorial = true,
        targetScore = 5,
        surviveSeconds = null
    )

    private fun level2Grow() = SnakeLevel(
        seed = 202L,
        levelNumber = 2,
        difficulty = Difficulty.BEGINNER,
        isTutorial = true,
        targetScore = 7
    )

    private fun level3Survive() = SnakeLevel(
        seed = 303L,
        levelNumber = 3,
        difficulty = Difficulty.EASY,
        isTutorial = true,
        targetScore = 8,
        surviveSeconds = 25
    )

    private fun level4Score() = SnakeLevel(
        seed = 404L,
        levelNumber = 4,
        difficulty = Difficulty.EASY,
        isTutorial = true,
        targetScore = 10
    )

    private fun level5Challenge() = SnakeLevel(
        seed = 505L,
        levelNumber = 5,
        difficulty = Difficulty.MEDIUM,
        isTutorial = true,
        targetScore = 14,
        surviveSeconds = 40
    )
}
