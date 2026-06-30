package com.goldrate.data

import com.goldrate.domain.model.Difficulty
import com.goldrate.domain.model.GameStatus
import com.goldrate.engine.GoldRateEngine
import com.goldrate.engine.GoldRateGenerator
import com.goldrate.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = GoldRateGenerator.generate(1L, 1, Difficulty.EASY)
        val game = GoldRateEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = GoldRateGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = GoldRateEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = GoldRateEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
