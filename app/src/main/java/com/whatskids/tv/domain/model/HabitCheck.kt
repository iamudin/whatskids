package com.whatskids.tv.domain.model

/** Satu kebiasaan yang dilakukan pada satu hari. [epochDay] dihitung dengan zona waktu TV. */
data class HabitCheck(val habit: CatalogId, val epochDay: Long)
