package com.whatskids.tv.domain.usecase

import com.whatskids.tv.domain.model.CatalogCard
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.CatalogRow
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.LessonProgress
import com.whatskids.tv.domain.model.RowKind
import com.whatskids.tv.domain.repository.CatalogRepository
import com.whatskids.tv.domain.repository.LessonRepository
import com.whatskids.tv.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

private const val MAX_CONTINUE_CARDS = 6

/**
 * Menyusun baris kartu sesuai usia dan aktivitas anak. Semua kartu berasal dari katalog
 * terkurasi, dan baris kosong tidak pernah dikirim ke layar.
 */
class ObserveCatalogRowsUseCase(
    private val catalog: CatalogRepository,
    private val lessons: LessonRepository,
    private val progress: ProgressRepository,
) {

    fun home(profile: ChildProfile): Flow<List<CatalogRow>> = rows(profile) { cards, recent ->
        val suitable = cards.filter { profile.ageGroup in it.item.ageGroups }
        listOf(
            CatalogRow(RowKind.SECTION, suitable.ofKind(CatalogKind.SECTION)),
            CatalogRow(RowKind.CONTINUE, recent.take(MAX_CONTINUE_CARDS)),
            CatalogRow(RowKind.TOPIC, suitable.ofKind(CatalogKind.TOPIC)),
            CatalogRow(RowKind.HABIT, suitable.ofKind(CatalogKind.HABIT)),
        )
    }

    /** Hanya topik yang sudah bisa dimainkan; yang sesuai usia tampil lebih dulu. */
    fun learning(profile: ChildProfile): Flow<List<CatalogRow>> = rows(profile) { cards, _ ->
        val (suitable, others) = cards.ofKind(CatalogKind.TOPIC)
            .filter { it.item.plannedPhase == null }
            .partition { profile.ageGroup in it.item.ageGroups }
        listOf(CatalogRow(RowKind.TOPIC, suitable), CatalogRow(RowKind.MORE_TOPICS, others))
    }

    private fun rows(
        profile: ChildProfile,
        build: (cards: List<CatalogCard>, recent: List<CatalogCard>) -> List<CatalogRow>,
    ): Flow<List<CatalogRow>> =
        combine(catalog.observeItems(), progress.observeProgress(profile.id)) { items, history ->
            val cards = items.map { item -> CatalogCard(item, progressOf(item, history)) }
            val recent = history.mapNotNull { played -> cards.find { it.item.id == played.topic } }
            build(cards, recent).filter { it.cards.isNotEmpty() }
        }

    private suspend fun progressOf(item: CatalogItem, history: List<LessonProgress>): Float? {
        val played = history.find { it.topic == item.id } ?: return null
        return played.fraction(lessons.getLesson(item.id)?.items?.size ?: 0)
    }

    private fun List<CatalogCard>.ofKind(kind: CatalogKind) = filter { it.item.id.kind == kind }
}
