package com.whatskids.tv.domain.repository

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogItem
import kotlinx.coroutines.flow.Flow

interface CatalogRepository {
    fun observeItems(): Flow<List<CatalogItem>>
    fun observeItem(id: CatalogId): Flow<CatalogItem?>
}
