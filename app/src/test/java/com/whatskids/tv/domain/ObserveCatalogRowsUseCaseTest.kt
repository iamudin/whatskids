package com.whatskids.tv.domain

import com.whatskids.tv.data.repository.LocalCatalogRepository
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.CatalogRow
import com.whatskids.tv.domain.model.ChildSettings
import com.whatskids.tv.domain.model.HabitCheck
import com.whatskids.tv.domain.model.LessonProgress
import com.whatskids.tv.domain.model.RowKind
import com.whatskids.tv.domain.model.VideoProgress
import com.whatskids.tv.domain.usecase.ObserveCatalogRowsUseCase
import com.whatskids.tv.testing.FakeHabitRepository
import com.whatskids.tv.testing.catalogSources
import com.whatskids.tv.testing.childProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun everySectionHasCards() = runTest {
        val sections = LocalCatalogRepository().observeItems().first()
            .filter { it.id.kind == CatalogKind.SECTION }

        sections.forEach { section ->
            val rows = useCase().section(section.id, young).first()
            assertTrue("${section.id} kosong", rows.isNotEmpty())
        }
    }

    @Test
    fun continueRowMixesLessonsAndVideosByTime() = runTest {
        val rows = ObserveCatalogRowsUseCase(
            catalogSources(
                progress = listOf(
                    LessonProgress(CatalogId.COLORS, 1, 2, 0, updatedAt = 30),
                    LessonProgress(CatalogId.SHAPES, 1, 2, 0, updatedAt = 10),
                ),
                videos = listOf(
                    VideoProgress(CatalogId.VIDEO_COUNT, 15_000, 30_000, false, 0, updatedAt = 20),
                    // Hanya disukai, belum pernah ditonton.
                    VideoProgress(CatalogId.VIDEO_COLORS, 0, 0, true, 0),
                ),
            ),
        ).home(young).first()

        assertEquals(listOf(CatalogId.COLORS, CatalogId.VIDEO_COUNT, CatalogId.SHAPES), rows.ids(RowKind.CONTINUE))
    }

    @Test
    fun favoriteVideosComeFirstAndAppearOnlyWhenTheyExist() = runTest {
        val favorite = VideoProgress(CatalogId.VIDEO_BEDTIME, 0, 0, isFavorite = true, completions = 0)
        val without = useCase().section(CatalogId.CINEMA, young).first()
        val with = ObserveCatalogRowsUseCase(catalogSources(videos = listOf(favorite)))
            .section(CatalogId.CINEMA, young).first()

        assertTrue(without.none { it.kind == RowKind.FAVORITE_VIDEO })
        assertEquals(RowKind.FAVORITE_VIDEO, with.first().kind)
        assertEquals(listOf(CatalogId.VIDEO_BEDTIME), with.ids(RowKind.FAVORITE_VIDEO))
    }

    @Test
    fun habitsAreMarkedDoneOnlyForToday() = runTest {
        val today = FakeHabitRepository.TODAY
        val rows = ObserveCatalogRowsUseCase(
            catalogSources(
                habits = listOf(
                    HabitCheck(CatalogId.WASH_HANDS, today),
                    HabitCheck(CatalogId.WASH_HANDS, today - 1),
                    HabitCheck(CatalogId.MAKE_BED, today - 1),
                ),
            ),
        ).home(young).first()

        val cards = rows.single { it.kind == RowKind.HABIT }.cards.associateBy { it.item.id }
        assertTrue(cards.getValue(CatalogId.WASH_HANDS).isDoneToday)
        assertEquals(2, cards.getValue(CatalogId.WASH_HANDS).stars)
        assertFalse(cards.getValue(CatalogId.MAKE_BED).isDoneToday)
    }

    @Test
    fun hiddenSectionsDisappearEverywhere() = runTest {
        val rows = ObserveCatalogRowsUseCase(
            catalogSources(
                progress = listOf(LessonProgress(CatalogId.COLORS, 1, 2, 0), LessonProgress(CatalogId.PUZZLE, 0, 1, 1)),
                settings = ChildSettings(hiddenSections = setOf(CatalogId.LEARNING, CatalogId.ACTIVITIES)),
            ),
        )
        val home = rows.home(young).first()

        assertFalse(CatalogId.LEARNING in home.ids(RowKind.SECTION))
        assertEquals(listOf(CatalogId.PUZZLE), home.ids(RowKind.CONTINUE))
        assertEquals(listOf(CatalogId.GUESS_SOUND), home.ids(RowKind.TOPIC))
        assertTrue(home.none { it.kind == RowKind.HABIT })
        // Laporan untuk orang tua tetap lengkap.
        assertEquals(2, rows.history(young).first().size)
    }

    private fun useCase(vararg progress: LessonProgress) =
        ObserveCatalogRowsUseCase(catalogSources(progress = progress.toList()))

    private fun List<CatalogRow>.ids(kind: RowKind) = single { it.kind == kind }.cards.map { it.item.id }
}
