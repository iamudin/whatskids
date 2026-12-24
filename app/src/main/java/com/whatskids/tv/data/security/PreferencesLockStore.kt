package com.whatskids.tv.data.security

import android.content.Context
import android.util.Base64
import androidx.core.content.edit

class PreferencesLockStore(context: Context) : LockStore {

    private val preferences = context.getSharedPreferences("parent_lock", Context.MODE_PRIVATE)

    override fun read(): LockRecord = LockRecord(
        hash = readHash(),
        failures = preferences.getInt("failures", 0),
        lockedUntil = preferences.getLong("locked_until", 0),
    )

    /** commit, bukan apply: percobaan yang gagal harus tersimpan sebelum PIN diperiksa. */
    override fun write(record: LockRecord) = preferences.edit(commit = true) {
        clear()
        record.hash?.let {
            putString("salt", Base64.encodeToString(it.salt, Base64.NO_WRAP))
            putString("value", Base64.encodeToString(it.value, Base64.NO_WRAP))
            putInt("iterations", it.iterations)
        }
        putInt("failures", record.failures)
        putLong("locked_until", record.lockedUntil)
    }

    private fun readHash(): PinHash? {
        val salt = preferences.getString("salt", null) ?: return null
        val value = preferences.getString("value", null) ?: return null
        return PinHash(
            salt = Base64.decode(salt, Base64.NO_WRAP),
            iterations = preferences.getInt("iterations", 0),
            value = Base64.decode(value, Base64.NO_WRAP),
        )
    }
}
