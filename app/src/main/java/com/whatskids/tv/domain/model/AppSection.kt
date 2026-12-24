package com.whatskids.tv.domain.model

/** [key] dipakai pada rute navigasi dan test, jadi jangan diubah setelah rilis. */
enum class SectionId(val key: String) {
    LEARNING("learning"),
    GAMES("games"),
    CINEMA("cinema"),
    STORIES("stories"),
    CREATIVE("creative"),
    ACTIVITIES("activities"),
    ;

    companion object {
        fun fromKey(key: String): SectionId? = entries.find { it.key == key }
    }
}

/** [plannedPhase] adalah fase pengembangan yang akan mengisi bagian ini dengan fitur nyata. */
data class AppSection(
    val id: SectionId,
    val plannedPhase: Int,
)
