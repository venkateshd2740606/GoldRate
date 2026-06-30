package com.goldrate.engine

import com.goldrate.domain.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GoldRateEngineTest {

    @Test
    fun tutorialLevel_isValidAndSolvable() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertTrue(GoldRateEngine.validateLevel(level))
    }

    @Test
    fun pour_updatesTubeState() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = GoldRateEngine.createInitialGame(level)
        assertTrue(GoldRateEngine.canPour(game, 0, 2))
        game = GoldRateEngine.pour(game, 0, 2)
        assertEquals(1, game.moves)
        assertTrue(game.tubes[2].isNotEmpty())
    }

    @Test
    fun solveTutorial_completesGame() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = GoldRateEngine.createInitialGame(level)
        val solution = GoldRateEngine.solve(game)!!
        solution.forEach { (from, to) ->
            game = GoldRateEngine.pour(game, from, to)
        }
        assertTrue(GoldRateEngine.isWon(game))
    }

    @Test
    fun generatedLevel_isValid() {
        val level = GoldRateGenerator.generate(12345L, 1, Difficulty.EASY)
        assertTrue(GoldRateEngine.validateLevel(level))
    }

    @Test
    fun tubeSelection_poursWhenSecondTubeSelected() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = GoldRateEngine.createInitialGame(level)
        game = GoldRateEngine.onTubeSelected(game, 0)
        assertEquals(0, game.selectedTubeId)
        game = GoldRateEngine.onTubeSelected(game, 2)
        assertEquals(1, game.moves)
    }

    @Test
    fun generator_sameSeed_producesSameLevel() {
        val a = GoldRateGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = GoldRateGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.initialTubes, b.initialTubes)
    }
}
