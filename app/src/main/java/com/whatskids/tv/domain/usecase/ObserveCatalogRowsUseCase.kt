package com.whatskids.tv.domain.usecase

import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogCard
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.CatalogRow
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.LessonProgress
import com.whatskids.tv.domain.model.RowKind
import com.whatskids.tv.domain.repository.CatalogRepository
import com.whatskids.tv.domain.repository.LessonRepository
import com.whatskids.tv.domain.repository.ProgressRepository
import com.whatskids.tv.domain.repository.StoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

private const val MAX_CONTINUE_CARDS = 6

/** Permainan yang ikut direkomendasikan di Home, di samping topik belajar. */
private val recommendedGames = mapOf(
    AgeGroup.TWO_TO_THREE to setOf(CatalogId.GUESS_SOUND),
    AgeGroup.FOUR_TO_FIVE to setOf(CatalogId.MATCH_SHAPE, CatalogId.PUZZLE),
)
private val matchingGames =
    setOf(CatalogId.MATCH_COLOR, CatalogId.MATCH_SHAPE, CatalogId.PUZZLE, CatalogId.SORT_OBJECTS)
private val calmStories = setOf(CatalogId.STORY_MOON, CatalogId.STORY_CLEAN)

/**
 * Menyusun baris kartu sesuai usia dan aktivitas anak. Semua kartu berasal dari katalog
 * terkurasi, dan baris kosong tidak pernah dikirim ke layar.
 */
class ObserveCatalogRowsUseCase(
    private val catalog: CatalogRepository,
    private val lessons: LessonRepository,
    private val stories: StoryRepository,
    private val progress: ProgressRepository,
) {

    fun home(profile: ChildProfile): Flow<List<CatalogRow>> = rows(profile) { cards, recent ->
        val suitable = cards.filter { profile.ageGroup in it.item.ageGroups }
        listOf(
            CatalogRow(RowKind.SECTION, suitable.ofKind(CatalogKind.SECTION)),
            CatalogRow(RowKind.CONTINUE, recent.take(MAX_CONTINUE_CARDS)),
            CatalogRow(RowKind.TOPIC, suitable.ofKind(CatalogKind.TOPIC) + suitable.recommendedGames(profile)),
            CatalogRow(RowKind.HABIT, suitable.ofKind(CatalogKind.HABIT)),
        )
    }

    /** Isi layar sebuah bagian di menu utama. Hanya memuat kartu yang sudah bisa dimainkan. */
    fun section(section: CatalogId, profile: ChildProfile): Flow<List<CatalogRow>> = rows(profile) { cards, _ ->
        val playable = cards.filter { it.item.plannedPhase == null }
        when (section) {
            CatalogId.LEARNING -> learningRows(playable, profile)
            CatalogId.GAMES -> gameRows(playable)
            CatalogId.STORIES -> storyRows(playable)
            CatalogId.CREATIVE -> creativeRows(playable)
            else -> emptyList()
        }
    }

    /** Topik yang sesuai usia tampil lebih dulu. */
    private fun learningRows(cards: List<CatalogCard>, profile: ChildProfile): List<CatalogRow> {
        val (suitable, others) = cards.ofKind(CatalogKind.TOPIC)
            .partition { profile.ageGroup in it.item.ageGroups }
        return listOf(CatalogRow(RowKind.TOPIC, suitable), CatalogRow(RowKind.MORE_TOPICS, others))
    }

    private fun gameRows(cards: List<CatalogCard>): List<CatalogRow> {
        val (matching, guessing) = cards.ofKind(CatalogKind.GAME).partition { it.item.id in matchingGames }
        return listOf(CatalogRow(RowKind.GUESSING_GAME, guessing), CatalogRow(RowKind.MATCHING_GAME, matching))
    }

    private fun storyRows(cards: List<CatalogCard>): List<CatalogRow> {
        val (calm, adventures) = cards.ofKind(CatalogKind.STORY).partition { it.item.id in calmStories }
        return listOf(CatalogRow(RowKind.STORY, adventures), CatalogRow(RowKind.CALM_STORY, calm))
    }

    private fun creativeRows(cards: List<CatalogCard>) = listOf(
        CatalogRow(RowKind.COLORING, cards.ofKind(CatalogKind.COLORING)),
        CatalogRow(
            RowKind.STUDIO,
            cards.ofKind(CatalogKind.STUDIO) + cards.filter { it.item.id == CatalogId.PATTERN },
        ),
    )

    private fun rows(
        profile: ChildProfile,
        build: (cards: List<CatalogCard>, recent: List<CatalogCard>) -> List<CatalogRow>,
    ): Flow<List<CatalogRow>> =
        combine(catalog.observeItems(), progress.observeProgress(profile.id)) { items, history ->
            val cards = items.map { item -> card(item, history.find { it.topic == item.id }) }
            val recent = history.mapNotNull { played -> cards.find { it.item.id == played.topic } }
            build(cards, recent).filter { it.cards.isNotEmpty() }
        }

    /** Pelajaran dan cerita punya garis kemajuan; permainan cukup menampilkan bintang. */
    private suspend fun card(item: CatalogItem, played: LessonProgress?): CatalogCard {
        if (played == null) return CatalogCard(item)
        val length = lessons.getLesson(item.id)?.items?.size ?: stories.getStory(item.id)?.pages?.size
        return CatalogCard(item, length?.let(played::fraction), played.completions)
    }

    private fun List<CatalogCard>.recommendedGames(profile: ChildProfile) =
        filter { it.item.id in recommendedGames.getValue(profile.ageGroup) }

    private fun List<CatalogCard>.ofKind(kind: CatalogKind) = filter { it.item.id.kind == kind }
}
