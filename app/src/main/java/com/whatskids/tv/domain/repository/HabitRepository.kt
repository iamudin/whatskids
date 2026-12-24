package com.whatskids.tv.domain.repository

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.HabitCheck
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun observeChecks(profileId: Long): Flow<List<HabitCheck>>

    /** Mencentang lagi pada hari yang sama tidak menambah apa pun. */
    suspend fun check(profileId: Long, habit: CatalogId)

    fun today(): Long
}
