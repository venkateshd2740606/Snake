package com.snake.engine

import com.snake.domain.model.Direction
import com.snake.domain.model.GameStatus
import com.snake.domain.model.SnakeGame
import com.snake.domain.model.SnakeLevel
import kotlin.random.Random

object SnakeEngine {
    const val GRID_SIZE = 20

    fun createInitialGame(level: SnakeLevel): SnakeGame {
        val size = level.gridSize
        val center = size / 2
        val snake = listOf(
            center to center,
            (center - 1) to center,
            (center - 2) to center
        )
        val food = spawnFood(snake, size, level.seed)
        return SnakeGame(
            level = level,
            snake = snake,
            direction = Direction.RIGHT,
            food = food,
            score = snake.size
        )
    }

    fun onSwipe(game: SnakeGame, newDirection: Direction): SnakeGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        if (isOpposite(game.direction, newDirection)) return game
        return step(game.copy(direction = newDirection))
    }

    fun tick(game: SnakeGame): SnakeGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        return step(game)
    }

    fun step(game: SnakeGame): SnakeGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        val size = game.level.gridSize
        val head = game.snake.first()
        val next = when (game.direction) {
            Direction.UP -> head.first to head.second - 1
            Direction.DOWN -> head.first to head.second + 1
            Direction.LEFT -> head.first - 1 to head.second
            Direction.RIGHT -> head.first + 1 to head.second
        }

        if (next.first !in 0 until size || next.second !in 0 until size) {
            return game.copy(
                status = GameStatus.FAILED,
                completedAt = System.currentTimeMillis(),
                lastPlayedAt = System.currentTimeMillis()
            )
        }
        if (next in game.snake) {
            return game.copy(
                status = GameStatus.FAILED,
                completedAt = System.currentTimeMillis(),
                lastPlayedAt = System.currentTimeMillis()
            )
        }

        val ate = next == game.food
        val newSnake = if (ate) {
            listOf(next) + game.snake
        } else {
            listOf(next) + game.snake.dropLast(1)
        }
        val newScore = newSnake.size
        val newFood = if (ate) spawnFood(newSnake, size, game.level.seed xor game.moves.toLong()) else game.food

        val winByScore = newScore >= game.level.targetScore && !game.level.isEndless
        val status = when {
            winByScore -> GameStatus.COMPLETED
            else -> GameStatus.IN_PROGRESS
        }

        return game.copy(
            snake = newSnake,
            food = newFood,
            score = newScore,
            moves = game.moves + 1,
            status = status,
            completedAt = if (status != GameStatus.IN_PROGRESS) System.currentTimeMillis() else game.completedAt,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    fun getHintDirection(game: SnakeGame): Direction? {
        if (game.status != GameStatus.IN_PROGRESS) return null
        return Direction.entries.firstOrNull { dir ->
            !isOpposite(game.direction, dir) && wouldSurvive(game, dir)
        }
    }

    fun applyHint(game: SnakeGame): SnakeGame {
        val dir = getHintDirection(game) ?: return game
        return onSwipe(game, dir).copy(hintsUsed = game.hintsUsed + 1)
    }

    fun validateLevel(level: SnakeLevel): Boolean =
        level.gridSize >= 8 && level.targetScore >= 4

    fun optimalMoveCount(game: SnakeGame): Int =
        (game.level.targetScore - game.score).coerceAtLeast(1)

    private fun wouldSurvive(game: SnakeGame, direction: Direction): Boolean {
        val size = game.level.gridSize
        val head = game.snake.first()
        val next = when (direction) {
            Direction.UP -> head.first to head.second - 1
            Direction.DOWN -> head.first to head.second + 1
            Direction.LEFT -> head.first - 1 to head.second
            Direction.RIGHT -> head.first + 1 to head.second
        }
        if (next.first !in 0 until size || next.second !in 0 until size) return false
        val body = if (game.food == next) game.snake else game.snake.dropLast(1)
        return next !in body
    }

    private fun spawnFood(snake: List<Pair<Int, Int>>, size: Int, seed: Long): Pair<Int, Int> {
        val rnd = Random(seed)
        val occupied = snake.toSet()
        val free = buildList {
            for (r in 0 until size) {
                for (c in 0 until size) {
                    val cell = r to c
                    if (cell !in occupied) add(cell)
                }
            }
        }
        return free[rnd.nextInt(free.size)]
    }

    private fun isOpposite(current: Direction, next: Direction): Boolean =
        (current == Direction.UP && next == Direction.DOWN) ||
            (current == Direction.DOWN && next == Direction.UP) ||
            (current == Direction.LEFT && next == Direction.RIGHT) ||
            (current == Direction.RIGHT && next == Direction.LEFT)
}
