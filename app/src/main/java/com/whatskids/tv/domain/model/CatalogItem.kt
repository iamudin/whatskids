package com.whatskids.tv.domain.model

enum class CatalogKind { SECTION, TOPIC, HABIT }

/** [key] dipakai pada rute navigasi dan test, jadi jangan diubah setelah rilis. */
enum class CatalogId(val key: String, val kind: CatalogKind) {
    LEARNING("learning", CatalogKind.SECTION),
    GAMES("games", CatalogKind.SECTION),
    CINEMA("cinema", CatalogKind.SECTION),
    STORIES("stories", CatalogKind.SECTION),
    CREATIVE("creative", CatalogKind.SECTION),
    ACTIVITIES("activities", CatalogKind.SECTION),

    COLORS("colors", CatalogKind.TOPIC),
    SHAPES("shapes", CatalogKind.TOPIC),
    SOUNDS("sounds", CatalogKind.TOPIC),
    ANIMALS("animals", CatalogKind.TOPIC),
    OBJECTS("objects", CatalogKind.TOPIC),
    LETTERS("letters", CatalogKind.TOPIC),
    NUMBERS("numbers", CatalogKind.TOPIC),
    COUNTING("counting", CatalogKind.TOPIC),
    MATCHING("matching", CatalogKind.TOPIC),
    PUZZLE("puzzle", CatalogKind.TOPIC),
    BASIC_LANGUAGE("basic_language", CatalogKind.TOPIC),

    TIDY_TOYS("tidy_toys", CatalogKind.HABIT),
    BRUSH_TEETH("brush_teeth", CatalogKind.HABIT),
    WASH_HANDS("wash_hands", CatalogKind.HABIT),
    MAKE_BED("make_bed", CatalogKind.HABIT),
    SHARE("share", CatalogKind.HABIT),
    THANK_YOU("thank_you", CatalogKind.HABIT),
    POLITE_WORDS("polite_words", CatalogKind.HABIT),
    ROUTINE("routine", CatalogKind.HABIT),
    ;

    companion object {
        fun fromKey(key: String): CatalogId? = entries.find { it.key == key }
    }
}

/** [plannedPhase] adalah fase pengembangan yang akan mengisi item ini dengan fitur nyata. */
data class CatalogItem(
    val id: CatalogId,
    val plannedPhase: Int,
    val ageGroups: Set<AgeGroup> = AgeGroup.entries.toSet(),
)

data class CatalogRow(
    val kind: CatalogKind,
    val items: List<CatalogItem>,
)
