package com.snake.multiplayer

import com.snake.domain.model.SnakeGame
import com.snake.domain.model.Difficulty
import com.snake.domain.model.MultiplayerMode
import com.snake.domain.model.MultiplayerSession
import com.snake.domain.model.Direction
import com.snake.engine.SnakeEngine
import com.snake.engine.SnakeGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: SnakeGame? = null
    private var botGame: SnakeGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = SnakeGenerator.generate(seed, 1, difficulty)
        val game = SnakeEngine.createInitialGame(level)
        playerGame = game
        botGame = game
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerName,
            remotePlayerName = botName,
            activePlayerName = playerName,
            isActive = true,
            seed = seed,
            difficulty = difficulty
        )
    }

    fun getPlayerGame(): SnakeGame? = playerGame

    fun applyPlayerSwipe(direction: Direction): SnakeGame? {
        val game = playerGame ?: return null
        val updated = SnakeEngine.onSwipe(game, direction)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyBotMove(): SnakeGame? {
        val game = botGame ?: return null
        val dir = SnakeEngine.getHintDirection(game) ?: return game
        val updated = SnakeEngine.onSwipe(game, dir)
        playerGame = updated
        botGame = updated
        val session = _session.value
        if (session != null) {
            _session.value = session.copy(
                remoteScore = session.remoteScore + if (updated.isCompleted) 1 else 0,
                activePlayerName = playerName
            )
        }
        return updated
    }

    fun onPlayerWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            localScore = session.localScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            remoteScore = session.remoteScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = SnakeGenerator.generate(
            newSeed,
            session.localScore + session.remoteScore + 1,
            session.difficulty
        )
        val game = SnakeEngine.createInitialGame(level)
        playerGame = game
        botGame = game
    }

    fun isBotThinking(): Boolean = false

    fun end() {
        _session.value = null
        playerGame = null
        botGame = null
    }
}
