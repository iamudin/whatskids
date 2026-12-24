package com.whatskids.tv.data.sync

import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.SyncStatus
import com.whatskids.tv.domain.repository.AccountRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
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
    private val now: () -> Long = System::currentTimeMillis,
) {

    private val requests = Channel<Unit>(Channel.CONFLATED)

    private val _status = MutableStateFlow(SyncStatus())
    val status: StateFlow<SyncStatus> = _status.asStateFlow()

    fun start(scope: CoroutineScope) {
        scope.launch { isOnline.collectLatest { if (it) request() } }
        scope.launch { account.account.collectLatest { request() } }
        scope.launch { for (request in requests) if (isOnline.first()) syncAll() }
    }

    fun request() {
        requests.trySend(Unit)
    }

    private suspend fun syncAll() {
        val isFamilyDone = attempt("kemajuan anak") { family.sync { account.account.value?.uid } }
        val isCatalogDone = attempt("katalog") { catalog.sync() }
        _status.update {
            if (isFamilyDone && isCatalogDone) SyncStatus(lastSuccessAt = now()) else it.copy(hasFailed = true)
        }
    }

    private suspend fun attempt(what: String, block: suspend () -> Unit): Boolean {
        try {
            withTimeout(TIMEOUT_MS) { block() }
            return true
        } catch (cause: Exception) {
            // Batas waktu juga berupa CancellationException, tetapi hanya menghentikan bagian ini.
            if (cause is CancellationException && cause !is TimeoutCancellationException) throw cause
            logger.error("Sinkronisasi $what tertunda", cause)
            return false
        }
    }
}
