package com.whatskids.tv.domain.model

object PinRules {
    const val LENGTH = 4

    /** Angka kembar dan angka berurutan adalah tebakan pertama siapa pun. */
    fun isTooEasy(pin: String): Boolean {
        val steps = pin.zipWithNext { a, b -> b - a }.toSet()
        return steps.size == 1 && steps.single() in -1..1
    }
}
