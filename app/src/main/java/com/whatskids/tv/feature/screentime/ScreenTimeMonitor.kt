package com.whatskids.tv.feature.screentime

import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.repository.UsageRepository
import com.whatskids.tv.domain.usecase.ObserveTimeLeftUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal const val TICK_SECONDS = 10
internal const val WARNING_SECONDS = 5 * 60

/**
 * Menghitung waktu bermain selama [watch] berjalan, yaitu saat layar anak benar-benar tampil.
 * Paling banyak [TICK_SECONDS] detik terakhir tidak terhitung ketika layar ditinggalkan.
 */
class ScreenTimeMonitor(
    private val usage: UsageRepository,
    private val timeLeft: ObserveTimeLeftUseCase,
    private val logger: Logger,
) {

    suspend fun watch(profileId: Long, onAlmostUp: () -> Unit, onTimeUp: () -> Unit) = coroutineScope {
        launch { count(profileId) }
        var hasWarned = false
        timeLeft(profileId).collect { seconds ->
            when {
                seconds == null || seconds > WARNING_SECONDS -> hasWarned = false
                seconds == 0 -> onTimeUp()
                !hasWarned -> {
                    hasWarned = true
                    onAlmostUp()
                }
            }
        }
    }

    private suspend fun count(profileId: Long) {
        while (true) {
            delay(TICK_SECONDS * 1_000L)
            try {
                usage.addSeconds(profileId, TICK_SECONDS)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (cause: Exception) {
                // Misalnya profilnya baru saja dihapus. Anak tidak perlu melihat kesalahan ini.
                logger.error("Gagal mencatat waktu bermain", cause)
            }
        }
    }
}
