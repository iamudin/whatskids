package com.whatskids.tv.data.repository

import com.whatskids.tv.data.local.CloudVideoDao
import com.whatskids.tv.data.local.CloudVideoEntity
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/** Isi bawaan aplikasi ditambah video terkurasi dari katalog cloud yang sudah tersalin di TV. */
class CombinedCatalogRepository(
    private val builtIn: CatalogRepository,
    private val cloudVideos: CloudVideoDao,
) : CatalogRepository {

    override fun observeItems(): Flow<List<CatalogItem>> =
        combine(builtIn.observeItems(), cloudVideos.observeAll()) { items, videos ->
            items + videos.map { it.toItem() }
        }

    override fun observeItem(id: CatalogId): Flow<CatalogItem?> =
        observeItems().map { list -> list.find { it.id == id } }

    private fun CloudVideoEntity.toItem() = CatalogItem(
        id = CatalogId.cloudVideo(id),
        ageGroups = AgeGroup.entries.filter { it.maxAge >= ageMin && it.minAge <= ageMax }.toSet(),
        cloud = CatalogItem.Cloud(
            title = title,
            language = LearningLanguage.entries.find { it.key == languageKey },
            thumbnailFile = thumbnailFile,
        ),
    )
}
