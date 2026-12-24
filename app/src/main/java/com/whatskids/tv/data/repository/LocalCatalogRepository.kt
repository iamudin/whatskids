package com.whatskids.tv.data.repository

import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** Katalog bawaan aplikasi: terkurasi dan selalu tersedia tanpa internet. */
class LocalCatalogRepository : CatalogRepository {

    private val topicAges = mapOf(
        CatalogId.COLORS to AgeGroup.TWO_TO_THREE,
        CatalogId.SHAPES to AgeGroup.TWO_TO_THREE,
        CatalogId.SOUNDS to AgeGroup.TWO_TO_THREE,
        CatalogId.ANIMALS to AgeGroup.TWO_TO_THREE,
        CatalogId.OBJECTS to AgeGroup.TWO_TO_THREE,
        CatalogId.LETTERS to AgeGroup.FOUR_TO_FIVE,
        CatalogId.NUMBERS to AgeGroup.FOUR_TO_FIVE,
        CatalogId.COUNTING to AgeGroup.FOUR_TO_FIVE,
        CatalogId.BASIC_LANGUAGE to AgeGroup.FOUR_TO_FIVE,
    )

    /** Isi yang tidak punya batasan di [topicAges] cocok untuk semua usia. */
    private val items = CatalogId.entries.map { id ->
        CatalogItem(id, topicAges[id]?.let(::setOf) ?: AgeGroup.entries.toSet())
    }

    override fun observeItems(): Flow<List<CatalogItem>> = flowOf(items)

    override fun observeItem(id: CatalogId): Flow<CatalogItem?> =
        observeItems().map { list -> list.find { it.id == id } }
}
