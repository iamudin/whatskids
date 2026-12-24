package com.whatskids.tv.domain.usecase

import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogCard
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.CatalogRow
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.ChildSettings
import com.whatskids.tv.domain.model.HabitCheck
import com.whatskids.tv.domain.model.LessonProgress
import com.whatskids.tv.domain.model.RowKind
import com.whatskids.tv.domain.model.VideoProgress
import com.whatskids.tv.domain.repository.CatalogRepository
import com.whatskids.tv.domain.repository.ChildSettingsRepository
import com.whatskids.tv.domain.repository.HabitRepository
import com.whatskids.tv.domain.repository.LessonRepository
import com.whatskids.tv.domain.repository.ProgressRepository
import com.whatskids.tv.domain.repository.StoryRepository
import com.whatskids.tv.domain.repository.VideoHistoryRepository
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
private val calmVideos = setOf(CatalogId.VIDEO_WASH_HANDS, CatalogId.VIDEO_BEDTIME)

/** Semua sumber yang menentukan isi dan tanda pada kartu. */
class CatalogSources(
    val catalog: CatalogRepository,
    val lessons: LessonRepository,
    val stories: StoryRepository,
    val progress: ProgressRepository,
    val videos: VideoHistoryRepository,
    val habits: HabitRepository,
    val settings: ChildSettingsRepository,
)

/**
 * Menyusun baris kartu sesuai usia dan aktivitas anak. Semua kartu berasal dari katalog
 * terkurasi, dan baris kosong tidak pernah dikirim ke layar.
 */
class ObserveCatalogRowsUseCase(private val sources: CatalogSources) {

    private class History(
        val lessons: List<LessonProgress>,
        val videos: List<VideoProgress>,
        val habits: List<HabitCheck>,
    ) {
        /** Aktivitas yang bisa dilanjutkan, dari yang paling baru. */
        fun recent(): List<CatalogId> {
            val played = lessons.map { it.topic to it.updatedAt }
            val watched = videos.filter { it.wasWatched }.map { it.video to it.updatedAt }
            return (played + watched).sortedByDescending { it.second }.map { it.first }
        }
    }

    /** Semua yang pernah dibuka anak, dari yang terbaru. Bagian yang kini disembunyikan tetap termasuk. */
    fun history(profile: ChildProfile): Flow<List<CatalogCard>> = observe(profile) { items, history ->
        val byId = items.associateBy { it.id }
        history.recent().mapNotNull { id -> byId[id]?.let { card(it, history) } }
    }

    fun home(profile: ChildProfile): Flow<List<CatalogRow>> = rows(profile) { cards, history ->
        val suitable = cards.filter { profile.ageGroup in it.item.ageGroups }
        val recent = history.recent().mapNotNull { id -> cards.find { it.item.id == id } }
        val games = suitable.filter { it.item.id in recommendedGames.getValue(profile.ageGroup) }
        listOf(
            CatalogRow(RowKind.SECTION, suitable.ofKind(CatalogKind.SECTION)),
            CatalogRow(RowKind.CONTINUE, recent.take(MAX_CONTINUE_CARDS)),
            CatalogRow(RowKind.TOPIC, suitable.ofKind(CatalogKind.TOPIC) + games),
            CatalogRow(RowKind.HABIT, suitable.ofKind(CatalogKind.HABIT)),
        )
    }

    /** Isi layar sebuah bagian di menu utama. */
    fun section(section: CatalogId, profile: ChildProfile): Flow<List<CatalogRow>> =
        rows(profile) { cards, history ->
            when (section) {
                CatalogId.LEARNING -> cards.ofKind(CatalogKind.TOPIC)
                    .split(RowKind.TOPIC, RowKind.MORE_TOPICS) { profile.ageGroup in it.item.ageGroups }
                CatalogId.GAMES -> cards.ofKind(CatalogKind.GAME)
                    .split(RowKind.GUESSING_GAME, RowKind.MATCHING_GAME) { it.item.id !in matchingGames }
                CatalogId.STORIES -> cards.ofKind(CatalogKind.STORY)
                    .split(RowKind.STORY, RowKind.CALM_STORY) { it.item.id !in calmStories }
                CatalogId.CREATIVE -> creativeRows(cards)
                CatalogId.CINEMA -> videoRows(cards.ofKind(CatalogKind.VIDEO), history)
                CatalogId.ACTIVITIES -> listOf(
                    CatalogRow(RowKind.MOVE, cards.ofKind(CatalogKind.MOVE)),
                    CatalogRow(RowKind.HABIT, cards.ofKind(CatalogKind.HABIT)),
                )
                else -> emptyList()
            }
        }

    private fun creativeRows(cards: List<CatalogCard>) = listOf(
        CatalogRow(RowKind.COLORING, cards.ofKind(CatalogKind.COLORING)),
        CatalogRow(
            RowKind.STUDIO,
            cards.ofKind(CatalogKind.STUDIO) + cards.filter { it.item.id == CatalogId.PATTERN },
        ),
    )

    private fun videoRows(cards: List<CatalogCard>, history: History): List<CatalogRow> {
        val favorites = history.videos.filter { it.isFavorite }.map { it.video }
        val (picked, builtIn) = cards.partition { it.item.cloud != null }
        return listOf(
            CatalogRow(RowKind.FAVORITE_VIDEO, cards.filter { it.item.id in favorites }),
            CatalogRow(RowKind.PICKED_VIDEO, picked),
        ) + builtIn.split(RowKind.LEARNING_VIDEO, RowKind.CALM_VIDEO) { it.item.id !in calmVideos }
    }

    private fun rows(
        profile: ChildProfile,
        build: (cards: List<CatalogCard>, history: History) -> List<CatalogRow>,
    ): Flow<List<CatalogRow>> {
        val cards = observe(profile) { items, history -> items.map { card(it, history) } to history }
        return combine(cards, sources.settings.observeSettings(profile.id)) { (cards, history), settings ->
            build(cards.filterNot { it.isHidden(settings) }, history).filter { it.cards.isNotEmpty() }
        }
    }

    private fun <T> observe(
        profile: ChildProfile,
        build: suspend (items: List<CatalogItem>, history: History) -> T,
    ): Flow<T> = combine(
        sources.catalog.observeItems(),
        sources.progress.observeProgress(profile.id),
        sources.videos.observeHistory(profile.id),
        sources.habits.observeChecks(profile.id),
    ) { items, lessons, videos, habits ->
        build(items.filter { it.suits(profile) }, History(lessons, videos, habits))
    }

    private fun CatalogCard.isHidden(settings: ChildSettings): Boolean =
        (item.id.kind.section ?: item.id) in settings.hiddenSections

    /** Isi bawaan selalu ada. Isi dari cloud hanya tampil bila usia dan bahasanya cocok. */
    private fun CatalogItem.suits(profile: ChildProfile): Boolean =
        cloud == null || (profile.ageGroup in ageGroups && (cloud.language ?: profile.language) == profile.language)

    /** Pelajaran, cerita, dan video punya garis kemajuan; permainan cukup menampilkan bintang. */
    private suspend fun card(item: CatalogItem, history: History): CatalogCard = when (item.id.kind) {
        CatalogKind.VIDEO -> {
            val watched = history.videos.find { it.video == item.id && it.wasWatched }
            CatalogCard(item, watched?.fraction, watched?.completions ?: 0, lastPlayedAt = watched?.updatedAt)
        }
        CatalogKind.HABIT -> {
            val days = history.habits.filter { it.habit == item.id }.map { it.epochDay }
            CatalogCard(item, stars = days.size, isDoneToday = sources.habits.today() in days)
        }
        else -> {
            val played = history.lessons.find { it.topic == item.id }
            CatalogCard(
                item = item,
                progress = played?.let { progress -> lengthOf(item.id)?.let(progress::fraction) },
                stars = played?.completions ?: 0,
                lastPlayedAt = played?.updatedAt,
            )
        }
    }

    private suspend fun lengthOf(id: CatalogId): Int? =
        sources.lessons.getLesson(id)?.items?.size ?: sources.stories.getStory(id)?.pages?.size

    private fun List<CatalogCard>.ofKind(kind: CatalogKind) = filter { it.item.id.kind == kind }

    private fun List<CatalogCard>.split(
        first: RowKind,
        second: RowKind,
        belongsToFirst: (CatalogCard) -> Boolean,
    ): List<CatalogRow> {
        val (matching, others) = partition(belongsToFirst)
        return listOf(CatalogRow(first, matching), CatalogRow(second, others))
    }
}
