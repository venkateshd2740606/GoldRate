package com.goldrate.domain.repository

import com.goldrate.domain.model.Achievement
import com.goldrate.domain.model.ChallengeRecord
import com.goldrate.domain.model.ChallengeType
import com.goldrate.domain.model.GoldRateGame
import com.goldrate.domain.model.GoldRateLevel
import com.goldrate.domain.model.Difficulty
import com.goldrate.domain.model.EconomyState
import com.goldrate.domain.model.PuzzleProfile
import com.goldrate.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): GoldRateGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): GoldRateGame
    suspend fun createTutorialGame(tutorialIndex: Int): GoldRateGame?
    suspend fun createEndlessGame(wave: Int): GoldRateGame
    suspend fun saveGame(game: GoldRateGame): Long
    suspend fun getGame(gameId: Long): GoldRateGame?
    suspend fun getInProgressGame(): GoldRateGame?
    fun observeInProgressGame(): Flow<GoldRateGame?>
    suspend fun completeGame(game: GoldRateGame): GoldRateGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): GoldRateLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): GoldRateGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: GoldRateGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: GoldRateGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.goldrate.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.goldrate.domain.model.UserPreferences) -> com.goldrate.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
