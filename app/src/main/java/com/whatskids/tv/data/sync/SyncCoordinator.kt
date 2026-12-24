package com.whatskids.tv.data.sync

import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.repository.AccountRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TIMEOUT_MS = 5 * 60_000L

/**
 * Menjalankan sinkronisasi saat aplikasi dibuka atau ditutup, saat internet tersambung, dan saat
 * orang tua masuk akun. Permintaan yang datang bersamaan digabung, dan kegagalan dicoba lagi pada
 * kesempatan berikutnya tanpa mengganggu anak.
 */
class SyncCoordinator(
    private val account: AccountRepository,
    private val isOnline: Flow<Boolean>,
    private val family: FamilySync,
    private val catalog: CatalogSync,
    private val logger: Logger,
) {

    private val requests = Channel<Unit>(Channel.CONFLATED)

    fun start(scope: CoroutineScope) {
        scope.launch { isOnline.collectLatest { if (it) request() } }
        scope.launch { account.account.collectLatest { request() } }
        scope.launch { for (request in requests) if (isOnline.first()) syncAll() }
    }

    fun request() {
        requests.trySend(Unit)
    }

    private suspend fun syncAll() {
        attempt("kemajuan anak") { family.sync { account.account.value?.uid } }
        attempt("katalog") { catalog.sync() }
    }

    private suspend fun attempt(what: String, block: suspend () -> Unit) {
        try {
            withTimeout(TIMEOUT_MS) { block() }
        } catch (cause: Exception) {
            // Batas waktu juga berupa CancellationException, tetapi hanya menghentikan bagian ini.
            if (cause is CancellationException && cause !is TimeoutCancellationException) throw cause
            logger.error("Sinkronisasi $what tertunda", cause)
        }
    }
}
