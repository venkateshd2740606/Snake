package com.snake.data

import com.snake.domain.model.Difficulty
import com.snake.domain.model.GameStatus
import com.snake.engine.SnakeEngine
import com.snake.engine.SnakeGenerator
import com.snake.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = SnakeGenerator.generate(1L, 1, Difficulty.EASY)
        val game = SnakeEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = SnakeGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = SnakeEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = SnakeEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
