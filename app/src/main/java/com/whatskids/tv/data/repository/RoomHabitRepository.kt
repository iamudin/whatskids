package com.whatskids.tv.data.repository

import com.whatskids.tv.data.local.HabitCheckDao
import com.whatskids.tv.data.local.HabitCheckEntity
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.HabitCheck
import com.whatskids.tv.domain.repository.HabitRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomHabitRepository(
    private val dao: HabitCheckDao,
    private val currentDate: () -> LocalDate = LocalDate::now,
) : HabitRepository {

    override fun observeChecks(profileId: Long): Flow<List<HabitCheck>> =
        dao.observeByProfile(profileId).map { list ->
            list.mapNotNull { entity -> CatalogId.fromKey(entity.habitKey)?.let { HabitCheck(it, entity.epochDay) } }
        }

    override suspend fun check(profileId: Long, habit: CatalogId) =
        dao.insert(HabitCheckEntity(profileId, habit.key, today()))

    override fun today(): Long = currentDate().toEpochDay()
}
