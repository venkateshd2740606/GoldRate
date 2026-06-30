package com.goldrate.multiplayer

import com.goldrate.domain.model.GoldRateGame
import com.goldrate.domain.model.Difficulty
import com.goldrate.domain.model.MultiplayerMode
import com.goldrate.domain.model.MultiplayerSession
import com.goldrate.engine.GoldRateEngine
import com.goldrate.engine.GoldRateGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: GoldRateGame? = null
    private var botGame: GoldRateGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = GoldRateGenerator.generate(seed, 1, difficulty)
        val game = GoldRateEngine.createInitialGame(level)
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

    fun getPlayerGame(): GoldRateGame? = playerGame

    fun applyPlayerTubeClick(tubeId: Int): GoldRateGame? {
        val game = playerGame ?: return null
        val updated = GoldRateEngine.onTubeSelected(game, tubeId)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyBotMove(): GoldRateGame? {
        val game = botGame ?: return null
        val hint = GoldRateEngine.getHintMove(game) ?: return game
        var updated = GoldRateEngine.onTubeSelected(game, hint.first)
        if (updated.selectedTubeId != null) {
            updated = GoldRateEngine.onTubeSelected(updated, hint.second)
        }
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
        val level = GoldRateGenerator.generate(newSeed, session.localScore + session.remoteScore + 1, session.difficulty)
        val game = GoldRateEngine.createInitialGame(level)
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
