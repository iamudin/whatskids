package com.whatskids.tv.domain.model

enum class CatalogKind { SECTION, TOPIC, GAME, HABIT }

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
    BASIC_LANGUAGE("basic_language", CatalogKind.TOPIC),
    BODY("body", CatalogKind.TOPIC),
    VEHICLES("vehicles", CatalogKind.TOPIC),

    GUESS_PICTURE("guess_picture", CatalogKind.GAME),
    GUESS_SOUND("guess_sound", CatalogKind.GAME),
    PICK_PICTURE("pick_picture", CatalogKind.GAME),
    COUNT_OBJECTS("count_objects", CatalogKind.GAME),
    MATCH_COLOR("match_color", CatalogKind.GAME),
    MATCH_SHAPE("match_shape", CatalogKind.GAME),
    PUZZLE("puzzle", CatalogKind.GAME),
    SORT_OBJECTS("sort_objects", CatalogKind.GAME),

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

/** [plannedPhase] adalah fase yang akan mengisi item ini, atau null bila sudah bisa dimainkan. */
data class CatalogItem(
    val id: CatalogId,
    val plannedPhase: Int?,
    val ageGroups: Set<AgeGroup> = AgeGroup.entries.toSet(),
)

/** [progress] 0..1 atau null bila belum pernah dibuka. [stars] adalah berapa kali diselesaikan. */
data class CatalogCard(
    val item: CatalogItem,
    val progress: Float? = null,
    val stars: Int = 0,
)

enum class RowKind { SECTION, CONTINUE, TOPIC, MORE_TOPICS, GUESSING_GAME, MATCHING_GAME, HABIT }

data class CatalogRow(
    val kind: RowKind,
    val cards: List<CatalogCard>,
)
