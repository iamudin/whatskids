package com.whatskids.tv.data.repository

import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** Katalog bawaan aplikasi: terkurasi dan selalu tersedia tanpa internet. */
class LocalCatalogRepository : CatalogRepository {

    private val sections = listOf(
        CatalogItem(CatalogId.LEARNING, plannedPhase = null),
        CatalogItem(CatalogId.GAMES, plannedPhase = 4),
        CatalogItem(CatalogId.CINEMA, plannedPhase = 6),
        CatalogItem(CatalogId.STORIES, plannedPhase = 5),
        CatalogItem(CatalogId.CREATIVE, plannedPhase = 5),
        CatalogItem(CatalogId.ACTIVITIES, plannedPhase = 6),
    )

    private val topics = listOf(
        topic(CatalogId.COLORS, AgeGroup.TWO_TO_THREE),
        topic(CatalogId.SHAPES, AgeGroup.TWO_TO_THREE),
        topic(CatalogId.SOUNDS, AgeGroup.TWO_TO_THREE),
        topic(CatalogId.ANIMALS, AgeGroup.TWO_TO_THREE),
        topic(CatalogId.OBJECTS, AgeGroup.TWO_TO_THREE),
        CatalogItem(CatalogId.BODY, plannedPhase = null),
        CatalogItem(CatalogId.VEHICLES, plannedPhase = null),
        topic(CatalogId.LETTERS, AgeGroup.FOUR_TO_FIVE),
        topic(CatalogId.NUMBERS, AgeGroup.FOUR_TO_FIVE),
        topic(CatalogId.COUNTING, AgeGroup.FOUR_TO_FIVE),
        topic(CatalogId.MATCHING, AgeGroup.FOUR_TO_FIVE, plannedPhase = 4),
        topic(CatalogId.PUZZLE, AgeGroup.FOUR_TO_FIVE, plannedPhase = 4),
        topic(CatalogId.BASIC_LANGUAGE, AgeGroup.FOUR_TO_FIVE),
    )

    private val habits = CatalogId.entries
        .filter { it.kind == CatalogKind.HABIT }
        .map { CatalogItem(it, plannedPhase = 6) }

    private val items = sections + topics + habits

    override fun observeItems(): Flow<List<CatalogItem>> = flowOf(items)

    override fun observeItem(id: CatalogId): Flow<CatalogItem?> =
        observeItems().map { list -> list.find { it.id == id } }

    private fun topic(id: CatalogId, ageGroup: AgeGroup, plannedPhase: Int? = null) =
        CatalogItem(id, plannedPhase, setOf(ageGroup))
}
