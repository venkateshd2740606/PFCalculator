package com.pfcalculator.domain.repository

import com.pfcalculator.domain.model.Achievement
import com.pfcalculator.domain.model.ChallengeRecord
import com.pfcalculator.domain.model.ChallengeType
import com.pfcalculator.domain.model.PFCalculatorGame
import com.pfcalculator.domain.model.PFCalculatorLevel
import com.pfcalculator.domain.model.Difficulty
import com.pfcalculator.domain.model.EconomyState
import com.pfcalculator.domain.model.PuzzleProfile
import com.pfcalculator.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): PFCalculatorGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): PFCalculatorGame
    suspend fun createTutorialGame(tutorialIndex: Int): PFCalculatorGame?
    suspend fun createEndlessGame(wave: Int): PFCalculatorGame
    suspend fun saveGame(game: PFCalculatorGame): Long
    suspend fun getGame(gameId: Long): PFCalculatorGame?
    suspend fun getInProgressGame(): PFCalculatorGame?
    fun observeInProgressGame(): Flow<PFCalculatorGame?>
    suspend fun completeGame(game: PFCalculatorGame): PFCalculatorGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): PFCalculatorLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): PFCalculatorGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: PFCalculatorGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: PFCalculatorGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.pfcalculator.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.pfcalculator.domain.model.UserPreferences) -> com.pfcalculator.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
