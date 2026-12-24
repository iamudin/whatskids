package com.whatskids.tv.domain

import com.whatskids.tv.data.repository.LocalLessonRepository
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.QuizBuilder
import kotlin.random.Random
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizBuilderTest {

    @Test
    fun difficultyFollowsTheAge() = runTest {
        val young = questions(seed = 1, AgeGroup.TWO_TO_THREE)
        val older = questions(seed = 1, AgeGroup.FOUR_TO_FIVE)

        assertEquals(3, young.size)
        assertTrue(young.all { it.options.size == 2 })
        assertEquals(5, older.size)
        assertTrue(older.all { it.options.size == 3 })
    }

    @Test
    fun everyQuestionCanBeAnsweredAndNeverRepeats() = runTest {
        repeat(200) { seed ->
            val quiz = questions(seed, AgeGroup.FOUR_TO_FIVE)
            assertEquals(quiz.size, quiz.map { it.target.id }.toSet().size)
            quiz.forEach { question ->
                assertTrue(question.target in question.options)
                assertEquals(question.options.size, question.options.map { it.id }.toSet().size)
            }
        }
    }

    private suspend fun questions(seed: Int, ageGroup: AgeGroup) = QuizBuilder(Random(seed))
        .build(checkNotNull(LocalLessonRepository().getLesson(CatalogId.ANIMALS)), ageGroup)
}
