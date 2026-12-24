package com.whatskids.tv.domain.model

/** Aturan untuk satu anak. [dailyLimitMinutes] null berarti tanpa batas. */
data class ChildSettings(
    val dailyLimitMinutes: Int? = null,
    val hiddenSections: Set<CatalogId> = emptySet(),
) {
    companion object {
        val LIMIT_OPTIONS: List<Int?> = listOf(null, 15, 30, 45, 60, 90, 120)
        const val EXTRA_MINUTES = 15
    }
}

/** Lama bermain pada satu hari. [bonusSeconds] adalah tambahan waktu dari orang tua untuk hari itu. */
data class DailyUsage(val epochDay: Long, val seconds: Int, val bonusSeconds: Int = 0)

data class SyncStatus(val lastSuccessAt: Long? = null, val hasFailed: Boolean = false)
