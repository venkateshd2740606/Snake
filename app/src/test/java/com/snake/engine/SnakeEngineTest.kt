package com.snake.engine

import com.snake.domain.model.Direction
import com.snake.domain.model.Difficulty
import com.snake.domain.model.GameStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SnakeEngineTest {

    @Test
    fun createInitialGame_hasSnakeAndFood() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        val game = SnakeEngine.createInitialGame(level)
        assertEquals(3, game.snake.size)
        assertNotNull(game.food)
        assertEquals(Direction.RIGHT, game.direction)
    }

    @Test
    fun onSwipe_movesSnake() {
        val level = SnakeGenerator.generate(42L, 1, Difficulty.EASY)
        val game = SnakeEngine.createInitialGame(level)
        val updated = SnakeEngine.onSwipe(game, Direction.DOWN)
        assertEquals(1, updated.moves)
        assertFalse(updated.snake.first() == game.snake.first())
    }

    @Test
    fun eatingFood_growsSnake() {
        val level = SnakeGenerator.generate(99L, 1, Difficulty.BEGINNER)
        val head = 10 to 10
        val food = 10 to 11
        val game = SnakeEngine.createInitialGame(level).copy(
            snake = listOf(head, 10 to 9, 10 to 8),
            direction = Direction.DOWN,
            food = food,
            score = 3
        )
        val updated = SnakeEngine.step(game)
        assertEquals(4, updated.snake.size)
        assertEquals(4, updated.score)
    }

    @Test
    fun wallCollision_failsGame() {
        val level = SnakeGenerator.generate(1L, 1, Difficulty.EASY)
        val game = SnakeEngine.createInitialGame(level).copy(
            snake = listOf(0 to 0, 0 to 1, 0 to 2),
            direction = Direction.UP
        )
        val updated = SnakeEngine.step(game)
        assertEquals(GameStatus.FAILED, updated.status)
    }

    @Test
    fun selfCollision_failsGame() {
        val level = SnakeGenerator.generate(2L, 1, Difficulty.EASY)
        val game = SnakeEngine.createInitialGame(level).copy(
            snake = listOf(5 to 5, 5 to 4, 4 to 4, 4 to 5),
            direction = Direction.LEFT,
            food = 0 to 0
        )
        val updated = SnakeEngine.step(game)
        assertEquals(GameStatus.FAILED, updated.status)
    }

    @Test
    fun targetScore_completesLevel() {
        val level = SnakeGenerator.generate(3L, 1, Difficulty.BEGINNER).copy(targetScore = 4)
        val game = SnakeEngine.createInitialGame(level).copy(
            snake = listOf(10 to 10, 10 to 9, 10 to 8, 10 to 7),
            score = 4,
            food = 0 to 0,
            direction = Direction.RIGHT
        )
        val updated = SnakeEngine.step(game)
        assertEquals(GameStatus.COMPLETED, updated.status)
    }

    @Test
    fun generator_sameSeed_sameLevel() {
        val a = SnakeGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = SnakeGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.targetScore, b.targetScore)
        assertEquals(a.seed, b.seed)
    }
}
