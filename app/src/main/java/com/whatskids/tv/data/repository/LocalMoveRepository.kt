package com.whatskids.tv.data.repository

import com.whatskids.tv.data.local.content.moveRoutines
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.MoveRoutine
import com.whatskids.tv.domain.repository.MoveRepository

class LocalMoveRepository : MoveRepository {

    private val routines by lazy { moveRoutines.associateBy { it.id } }

    override suspend fun getRoutine(id: CatalogId): MoveRoutine? = routines[id]
}
