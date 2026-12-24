package com.whatskids.tv.domain.usecase

import com.whatskids.tv.domain.repository.ChildSettingsRepository
import com.whatskids.tv.domain.repository.UsageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/** Sisa waktu bermain hari ini dalam detik, atau null bila orang tua tidak memasang batas. */
class ObserveTimeLeftUseCase(
    private val settings: ChildSettingsRepository,
    private val usage: UsageRepository,
) {

    operator fun invoke(profileId: Long): Flow<Int?> =
        combine(settings.observeSettings(profileId), usage.observeUsage(profileId)) { rules, days ->
            val today = days.find { it.epochDay == usage.today() }
            rules.dailyLimitMinutes?.let { minutes ->
                (minutes * 60 + (today?.bonusSeconds ?: 0) - (today?.seconds ?: 0)).coerceAtLeast(0)
            }
        }.distinctUntilChanged()
}
