package com.pfcalculator.data

import com.pfcalculator.domain.model.Difficulty
import com.pfcalculator.domain.model.GameStatus
import com.pfcalculator.engine.PFCalculatorEngine
import com.pfcalculator.engine.PFCalculatorGenerator
import com.pfcalculator.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = PFCalculatorGenerator.generate(1L, 1, Difficulty.EASY)
        val game = PFCalculatorEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = PFCalculatorGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = PFCalculatorEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = PFCalculatorEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
