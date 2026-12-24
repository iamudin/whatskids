package com.whatskids.tv.domain.repository

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.MoveRoutine

interface MoveRepository {
    suspend fun getRoutine(id: CatalogId): MoveRoutine?
}
