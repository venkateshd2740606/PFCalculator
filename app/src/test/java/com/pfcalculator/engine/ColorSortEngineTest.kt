package com.pfcalculator.engine

import com.pfcalculator.domain.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PFCalculatorEngineTest {

    @Test
    fun tutorialLevel_isValidAndSolvable() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertTrue(PFCalculatorEngine.validateLevel(level))
    }

    @Test
    fun pour_updatesTubeState() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = PFCalculatorEngine.createInitialGame(level)
        assertTrue(PFCalculatorEngine.canPour(game, 0, 2))
        game = PFCalculatorEngine.pour(game, 0, 2)
        assertEquals(1, game.moves)
        assertTrue(game.tubes[2].isNotEmpty())
    }

    @Test
    fun solveTutorial_completesGame() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = PFCalculatorEngine.createInitialGame(level)
        val solution = PFCalculatorEngine.solve(game)!!
        solution.forEach { (from, to) ->
            game = PFCalculatorEngine.pour(game, from, to)
        }
        assertTrue(PFCalculatorEngine.isWon(game))
    }

    @Test
    fun generatedLevel_isValid() {
        val level = PFCalculatorGenerator.generate(12345L, 1, Difficulty.EASY)
        assertTrue(PFCalculatorEngine.validateLevel(level))
    }

    @Test
    fun tubeSelection_poursWhenSecondTubeSelected() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = PFCalculatorEngine.createInitialGame(level)
        game = PFCalculatorEngine.onTubeSelected(game, 0)
        assertEquals(0, game.selectedTubeId)
        game = PFCalculatorEngine.onTubeSelected(game, 2)
        assertEquals(1, game.moves)
    }

    @Test
    fun generator_sameSeed_producesSameLevel() {
        val a = PFCalculatorGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = PFCalculatorGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.initialTubes, b.initialTubes)
    }
}
