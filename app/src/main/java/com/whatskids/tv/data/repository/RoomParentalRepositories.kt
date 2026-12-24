package com.whatskids.tv.data.repository

import com.whatskids.tv.data.local.ParentalControlsDao
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.ChildSettings
import com.whatskids.tv.domain.model.DailyUsage
import com.whatskids.tv.domain.repository.ChildSettingsRepository
import com.whatskids.tv.domain.repository.UsageRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomChildSettingsRepository(private val dao: ParentalControlsDao) : ChildSettingsRepository {

    override fun observeSettings(profileId: Long): Flow<ChildSettings> = dao.observeSettings(profileId).map { saved ->
        ChildSettings(
            dailyLimitMinutes = saved?.dailyLimitMinutes?.takeIf { it > 0 },
            hiddenSections = saved?.hiddenSections.orEmpty().split(',').mapNotNull(CatalogId::fromKey).toSet(),
        )
    }

    override suspend fun setDailyLimit(profileId: Long, minutes: Int?) =
        dao.updateSettings(profileId) { it.copy(dailyLimitMinutes = minutes ?: 0) }

    override suspend fun setHiddenSections(profileId: Long, sections: Set<CatalogId>) =
        dao.updateSettings(profileId) { old -> old.copy(hiddenSections = sections.joinToString(",") { it.key }) }
}

class RoomUsageRepository(
    private val dao: ParentalControlsDao,
    private val currentDate: () -> LocalDate = LocalDate::now,
) : UsageRepository {

    override fun observeUsage(profileId: Long): Flow<List<DailyUsage>> = dao.observeUsage(profileId).map { list ->
        list.map { DailyUsage(it.epochDay, it.seconds, it.bonusSeconds) }
    }

    override suspend fun addSeconds(profileId: Long, seconds: Int) =
        dao.updateUsage(profileId, today()) { it.copy(seconds = it.seconds + seconds) }

    override suspend fun addBonus(profileId: Long, seconds: Int) =
        dao.updateUsage(profileId, today()) { it.copy(bonusSeconds = it.bonusSeconds + seconds) }

    override fun today(): Long = currentDate().toEpochDay()
}
