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
        Log.e(TAG, message, cause)
    }

    private companion object {
        const val TAG = "WhatsKids"
    }
}
