package com.whatskids.tv.domain

import com.whatskids.tv.data.local.content.gameContent
import com.whatskids.tv.data.repository.LocalLessonRepository
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.LessonVisual
import com.whatskids.tv.domain.usecase.GameBuilder
import com.whatskids.tv.testing.assertAnswerable
import kotlin.random.Random
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameBuilderTest {

    private val choiceGames = CatalogId.entries.filter { it.kind == CatalogKind.GAME && it != CatalogId.PUZZLE }

    @Test
    fun everyChoiceGameHasAnswerableRoundsForBothAges() = runTest {
        repeat(100) { seed ->
            choiceGames.forEach { game ->
                assertEquals("$game", 4, builder(seed).choiceRounds(game, AgeGroup.TWO_TO_THREE).size)
                assertEquals("$game", 6, builder(seed).choiceRounds(game, AgeGroup.FOUR_TO_FIVE).size)
                AgeGroup.entries.flatMap { builder(seed).choiceRounds(game, it) }.forEach(::assertAnswerable)
            }
        }
    }

    @Test
    fun youngerChildrenChooseBetweenTwoAndCountToFive() = runTest {
        val rounds = builder(3).choiceRounds(CatalogId.COUNT_OBJECTS, AgeGroup.TWO_TO_THREE)

        assertTrue(rounds.all { it.options.size == 2 })
        assertTrue(rounds.all { (it.promptVisual as LessonVisual.Count).value <= 5 })
    }

    @Test
    fun sortingKeepsBasketsInPlaceAndNeverAsksAboutTheExamples() = runTest {
        repeat(100) { seed ->
            val rounds = builder(seed).choiceRounds(CatalogId.SORT_OBJECTS, AgeGroup.FOUR_TO_FIVE)
            assertEquals(1, rounds.map { it.options }.toSet().size)
            val examples = rounds.first().options.flatMap { (it.visual as LessonVisual.Group).pictures }
            assertTrue(rounds.none { (it.promptVisual as LessonVisual.Picture).picture in examples })
        }
    }

    @Test
    fun puzzleHasEveryPieceOnceAndIsAlwaysShuffled() = runTest {
        repeat(200) { seed ->
            AgeGroup.entries.forEach { age ->
                val board = builder(seed).puzzle(age)
                val solved = (0 until board.pieceCount).toList()
                assertEquals(solved, board.tray.sorted())
                assertNotEquals(solved, board.tray)
            }
        }
    }

    private suspend fun builder(seed: Int) =
        GameBuilder(gameContent, checkNotNull(LocalLessonRepository().getLesson(CatalogId.SOUNDS)), Random(seed))
}
