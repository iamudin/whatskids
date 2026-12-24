package com.whatskids.tv.domain

import com.whatskids.tv.data.repository.LocalCatalogRepository
import com.whatskids.tv.data.repository.LocalLessonRepository
import com.whatskids.tv.data.repository.LocalStoryRepository
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.CatalogRow
import com.whatskids.tv.domain.model.LessonProgress
import com.whatskids.tv.domain.model.RowKind
import com.whatskids.tv.domain.usecase.ObserveCatalogRowsUseCase
import com.whatskids.tv.testing.FakeProgressRepository
import com.whatskids.tv.testing.childProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveCatalogRowsUseCaseTest {

    private val young = childProfile(1, AgeGroup.TWO_TO_THREE)
    private val older = childProfile(1, AgeGroup.FOUR_TO_FIVE)

    @Test
    fun homeTopicsFollowTheChildsAge() = runTest {
        val youngTopics = useCase().home(young).first().ids(RowKind.TOPIC)
        val olderTopics = useCase().home(older).first().ids(RowKind.TOPIC)

        assertTrue(CatalogId.COLORS in youngTopics && CatalogId.LETTERS !in youngTopics)
        assertTrue(CatalogId.LETTERS in olderTopics && CatalogId.COLORS !in olderTopics)
    }

    @Test
    fun continueRowIsHiddenUntilSomethingWasPlayed() = runTest {
        assertNull(useCase().home(young).first().find { it.kind == RowKind.CONTINUE })
    }

    @Test
    fun continueRowKeepsTheMostRecentFirstWithProgress() = runTest {
        val rows = useCase(
            LessonProgress(CatalogId.ANIMALS, lastIndex = 5, seenCount = 6, completions = 0),
            LessonProgress(CatalogId.COLORS, lastIndex = 0, seenCount = 10, completions = 1),
        ).home(young).first()

        val cards = rows.single { it.kind == RowKind.CONTINUE }.cards
        assertEquals(listOf(CatalogId.ANIMALS, CatalogId.COLORS), cards.map { it.item.id })
        assertEquals(listOf(0.5f, 1f), cards.map { it.progress })
    }

    @Test
    fun learningShowsEveryPlayableTopicOnceWithSuitableOnesFirst() = runTest {
        val rows = useCase().section(CatalogId.LEARNING, young).first()
        val all = rows.flatMap { row -> row.cards.map { it.item } }

        assertEquals(listOf(RowKind.TOPIC, RowKind.MORE_TOPICS), rows.map { it.kind })
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertTrue(all.all { it.plannedPhase == null })
        assertTrue(CatalogId.LETTERS in rows.ids(RowKind.MORE_TOPICS))
    }

    @Test
    fun gamesShowStarsInsteadOfAProgressBar() = runTest {
        val rows = useCase(LessonProgress(CatalogId.PUZZLE, lastIndex = 0, seenCount = 0, completions = 3))
            .section(CatalogId.GAMES, older).first()

        assertEquals(listOf(RowKind.GUESSING_GAME, RowKind.MATCHING_GAME), rows.map { it.kind })
        val puzzle = rows.flatMap { it.cards }.single { it.item.id == CatalogId.PUZZLE }
        assertNull(puzzle.progress)
        assertEquals(3, puzzle.stars)
    }

    @Test
    fun everySectionThatClaimsToBeReadyHasCards() = runTest {
        val ready = LocalCatalogRepository().observeItems().first()
            .filter { it.id.kind == CatalogKind.SECTION && it.plannedPhase == null }

        ready.forEach { section ->
            val rows = useCase().section(section.id, young).first()
            assertTrue("${section.id} kosong", rows.isNotEmpty())
        }
    }

    private fun useCase(vararg progress: LessonProgress) = ObserveCatalogRowsUseCase(
        LocalCatalogRepository(),
        LocalLessonRepository(),
        LocalStoryRepository(),
        FakeProgressRepository(progress.toList()),
    )

    private fun List<CatalogRow>.ids(kind: RowKind) = single { it.kind == kind }.cards.map { it.item.id }
}
