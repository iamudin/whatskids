package com.whatskids.tv.domain.model

enum class CatalogKind { SECTION, TOPIC, GAME, STORY, COLORING, STUDIO, VIDEO, MOVE, HABIT }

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
    PATTERN("pattern", CatalogKind.GAME),

    STORY_RABBIT("story_rabbit", CatalogKind.STORY),
    STORY_DUCK("story_duck", CatalogKind.STORY),
    STORY_BIRD("story_bird", CatalogKind.STORY),
    STORY_FRIEND("story_friend", CatalogKind.STORY),
    STORY_MOON("story_moon", CatalogKind.STORY),
    STORY_CLEAN("story_clean", CatalogKind.STORY),

    COLOR_FISH("color_fish", CatalogKind.COLORING),
    COLOR_HOUSE("color_house", CatalogKind.COLORING),
    COLOR_CAR("color_car", CatalogKind.COLORING),
    COLOR_FLOWER("color_flower", CatalogKind.COLORING),
    COLOR_BUTTERFLY("color_butterfly", CatalogKind.COLORING),
    COLOR_ROCKET("color_rocket", CatalogKind.COLORING),
    DRAWING("drawing", CatalogKind.STUDIO),
    GALLERY("gallery", CatalogKind.STUDIO),

    VIDEO_COUNT("video_count", CatalogKind.VIDEO),
    VIDEO_ALPHABET("video_alphabet", CatalogKind.VIDEO),
    VIDEO_COLORS("video_colors", CatalogKind.VIDEO),
    VIDEO_ANIMALS("video_animals", CatalogKind.VIDEO),
    VIDEO_WASH_HANDS("video_wash_hands", CatalogKind.VIDEO),
    VIDEO_BEDTIME("video_bedtime", CatalogKind.VIDEO),

    MOVE_WARMUP("move_warmup", CatalogKind.MOVE),
    MOVE_DANCE("move_dance", CatalogKind.MOVE),
    MOVE_ANIMALS("move_animals", CatalogKind.MOVE),
    MOVE_FOLLOW("move_follow", CatalogKind.MOVE),
    MOVE_TOGETHER("move_together", CatalogKind.MOVE),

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

data class CatalogItem(
    val id: CatalogId,
    val ageGroups: Set<AgeGroup> = AgeGroup.entries.toSet(),
)

/** [progress] 0..1 atau null bila belum pernah dibuka. [stars] adalah berapa kali diselesaikan. */
data class CatalogCard(
    val item: CatalogItem,
    val progress: Float? = null,
    val stars: Int = 0,
    val isDoneToday: Boolean = false,
)

enum class RowKind {
    SECTION, CONTINUE, TOPIC, MORE_TOPICS, GUESSING_GAME, MATCHING_GAME, STORY, CALM_STORY,
    COLORING, STUDIO, FAVORITE_VIDEO, LEARNING_VIDEO, CALM_VIDEO, MOVE, HABIT,
}

data class CatalogRow(
    val kind: RowKind,
    val cards: List<CatalogCard>,
)
