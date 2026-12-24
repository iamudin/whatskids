package com.whatskids.tv.data.security

import com.whatskids.tv.domain.repository.ParentLock
import com.whatskids.tv.domain.repository.PinCheck
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val TRIES_PER_ROUND = 5
private val waitSeconds = listOf(30, 60, 120, 300, 900)

/** [failures] dan [lockedUntil] ikut tersimpan, jadi menutup aplikasi tidak menghapus masa tunggu. */
data class LockRecord(val hash: PinHash? = null, val failures: Int = 0, val lockedUntil: Long = 0)

interface LockStore {
    fun read(): LockRecord
    fun write(record: LockRecord)
}

class SecureParentLock(
    private val store: LockStore,
    private val hasher: PinHasher,
    private val now: () -> Long = System::currentTimeMillis,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ParentLock {

    private val mutex = Mutex()

    override val hasPin: Boolean get() = store.read().hash != null

    override suspend fun setPin(pin: String) = mutex.withLock {
        val hash = withContext(dispatcher) { hasher.hash(pin) }
        store.write(LockRecord(hash))
    }

    override suspend fun check(pin: String): PinCheck = mutex.withLock {
        val record = store.read()
        val hash = record.hash ?: return PinCheck.Wrong
        lockedSeconds(record).takeIf { it > 0 }?.let { return PinCheck.Locked(it) }

        // Dicatat gagal sebelum diperiksa, supaya mematikan TV di tengah jalan tidak memberi tebakan gratis.
        val failures = record.failures + 1
        val wait = if (failures % TRIES_PER_ROUND == 0) waitFor(failures) else 0
        store.write(record.copy(failures = failures, lockedUntil = if (wait > 0) now() + wait * 1_000L else 0))

        if (withContext(dispatcher) { hasher.matches(pin, hash) }) {
            store.write(LockRecord(hash))
            PinCheck.Correct
        } else if (wait > 0) {
            PinCheck.Locked(wait)
        } else {
            PinCheck.Wrong
        }
    }

    override fun lockedSeconds(): Int = lockedSeconds(store.read())

    /** Dibatasi masa tunggu terpanjang, supaya jam TV yang keliru tidak mengunci selamanya. */
    private fun lockedSeconds(record: LockRecord): Int {
        val left = (record.lockedUntil - now() + 999) / 1_000
        return left.coerceIn(0, waitFor(record.failures).toLong()).toInt()
    }

    private fun waitFor(failures: Int): Int =
        waitSeconds[(failures / TRIES_PER_ROUND - 1).coerceIn(waitSeconds.indices)]
}
