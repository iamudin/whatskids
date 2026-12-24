package com.whatskids.tv.core.common

import android.util.Log

/** Jangan pernah mencatat data anak, PIN, atau token melalui interface ini. */
interface Logger {
    fun debug(message: String)
    fun error(message: String, cause: Throwable? = null)
}

class AndroidLogger(private val isDebug: Boolean) : Logger {

    override fun debug(message: String) {
        if (isDebug) Log.d(TAG, message)
    }

    override fun error(message: String, cause: Throwable?) {
        // Pesan exception dari pustaka lain bisa memuat data, jadi rilis hanya mencatat jenisnya.
        if (isDebug) Log.e(TAG, message, cause) else Log.e(TAG, "$message: ${cause?.javaClass?.simpleName}")
    }

    private companion object {
        const val TAG = "WhatsKids"
    }
}
