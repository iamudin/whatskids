package com.whatskids.tv.data

import com.whatskids.tv.data.security.LockRecord
import com.whatskids.tv.data.security.LockStore
import com.whatskids.tv.data.security.PinHasher
import com.whatskids.tv.data.security.SecureParentLock
import com.whatskids.tv.domain.repository.PinCheck
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecureParentLockTest {

    private class MemoryStore : LockStore {
        var record = LockRecord()
        override fun read() = record
        override fun write(record: LockRecord) {
            this.record = record
        }
    }

    private val store = MemoryStore()
    private var clock = 1_000_000L

    @Test
    fun onlyTheRightPinOpens() = runTest {
        val lock = lock()
        assertFalse(lock.hasPin)
        lock.setPin("4827")

        assertTrue(lock.hasPin)
        assertEquals(PinCheck.Wrong, lock.check("4828"))
        assertEquals(PinCheck.Correct, lock.check("4827"))
        assertEquals(0, store.record.failures)
    }

    @Test
    fun pinIsNeverStoredAndTheSamePinLooksDifferent() = runTest {
        lock().setPin("4827")
        val first = checkNotNull(store.record.hash)
        lock().setPin("4827")
        val second = checkNotNull(store.record.hash)

        assertFalse(first.value.decodeToString().contains("4827"))
        assertFalse(first.value.contentEquals(second.value))
    }

    @Test
    fun copiedDataIsUselessWithoutTheDeviceKey() = runTest {
        lock().setPin("4827")

        assertEquals(PinCheck.Wrong, lock(deviceKey = "tv lain").check("4827"))
    }

    @Test
    fun fiveFailuresLockEvenTheRightPinAndSurviveARestart() = runTest {
        lock().setPin("4827")
        repeat(4) { assertEquals(PinCheck.Wrong, lock().check("0000")) }
        assertEquals(PinCheck.Locked(30), lock().check("0000"))

        assertEquals(PinCheck.Locked(30), lock().check("4827"))
        clock += 30_000
        assertEquals(PinCheck.Correct, lock().check("4827"))
    }

    @Test
    fun waitGrowsButNeverExceedsFifteenMinutes() = runTest {
        lock().setPin("4827")
        val waits = List(7) {
            repeat(4) { lock().check("0000") }
            val result = lock().check("0000") as PinCheck.Locked
            clock += result.seconds * 1_000L
            result.seconds
        }

        assertEquals(listOf(30, 60, 120, 300, 900, 900, 900), waits)
    }

    @Test
    fun movingTheClockBackDoesNotLockForever() = runTest {
        lock().setPin("4827")
        repeat(5) { lock().check("0000") }
        clock -= 10 * 24 * 3_600_000L

        assertEquals(30, lock().lockedSeconds())
    }

    private fun lock(deviceKey: String = "tv ini") = SecureParentLock(
        store = store,
        hasher = PinHasher(
            seal = { MessageDigest.getInstance("SHA-256").digest(it + deviceKey.toByteArray()) },
            iterations = 10,
        ),
        now = { clock },
        dispatcher = Dispatchers.Unconfined,
    )
}
