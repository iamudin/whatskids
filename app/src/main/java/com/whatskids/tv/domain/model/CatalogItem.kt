package com.whatskids.tv.domain.model

enum class CatalogKind {
    SECTION, TOPIC, GAME, STORY, COLORING, STUDIO, VIDEO, MOVE, HABIT;

    /** Bagian menu utama tempat isi jenis ini berada, atau null untuk bagian itu sendiri. */
    val section: CatalogId?
        get() = when (this) {
            SECTION -> null
            TOPIC -> CatalogId.LEARNING
            GAME -> CatalogId.GAMES
            STORY -> CatalogId.STORIES
            COLORING, STUDIO -> CatalogId.CREATIVE
            VIDEO -> CatalogId.CINEMA
            MOVE, HABIT -> CatalogId.ACTIVITIES
        }
}

/**
 * Id sebuah isi katalog. Isi bawaan terdaftar di bawah; video dari katalog cloud dibuat lewat
 * [cloudVideo]. [key] dipakai di database, rute navigasi, dan test, jadi jangan diubah setelah rilis.
 */
data class CatalogId(val key: String, val kind: CatalogKind) {

    /** Id dokumen di katalog cloud, atau null untuk isi bawaan. */
    val cloudContentId: String?
        get() = if (key.startsWith(CLOUD_PREFIX)) key.removePrefix(CLOUD_PREFIX) else null

    companion object {
        private const val CLOUD_PREFIX = "cloud:"
        private val all = mutableListOf<CatalogId>()

        /** Semua isi bawaan, sesuai urutan tampilnya. */
        val entries: List<CatalogId> get() = all

        val LEARNING = builtIn("learning", CatalogKind.SECTION)
        val GAMES = builtIn("games", CatalogKind.SECTION)
        val CINEMA = builtIn("cinema", CatalogKind.SECTION)
        val STORIES = builtIn("stories", CatalogKind.SECTION)
        val CREATIVE = builtIn("creative", CatalogKind.SECTION)
        val ACTIVITIES = builtIn("activities", CatalogKind.SECTION)

        val COLORS = builtIn("colors", CatalogKind.TOPIC)
        val SHAPES = builtIn("shapes", CatalogKind.TOPIC)
        val SOUNDS = builtIn("sounds", CatalogKind.TOPIC)
        val ANIMALS = builtIn("animals", CatalogKind.TOPIC)
        val OBJECTS = builtIn("objects", CatalogKind.TOPIC)
        val LETTERS = builtIn("letters", CatalogKind.TOPIC)
        val NUMBERS = builtIn("numbers", CatalogKind.TOPIC)
        val COUNTING = builtIn("counting", CatalogKind.TOPIC)
        val BASIC_LANGUAGE = builtIn("basic_language", CatalogKind.TOPIC)
        val BODY = builtIn("body", CatalogKind.TOPIC)
        val VEHICLES = builtIn("vehicles", CatalogKind.TOPIC)

        val GUESS_PICTURE = builtIn("guess_picture", CatalogKind.GAME)
        val GUESS_SOUND = builtIn("guess_sound", CatalogKind.GAME)
        val PICK_PICTURE = builtIn("pick_picture", CatalogKind.GAME)
        val COUNT_OBJECTS = builtIn("count_objects", CatalogKind.GAME)
        val MATCH_COLOR = builtIn("match_color", CatalogKind.GAME)
        val MATCH_SHAPE = builtIn("match_shape", CatalogKind.GAME)
        val PUZZLE = builtIn("puzzle", CatalogKind.GAME)
        val SORT_OBJECTS = builtIn("sort_objects", CatalogKind.GAME)
        val PATTERN = builtIn("pattern", CatalogKind.GAME)

        val STORY_RABBIT = builtIn("story_rabbit", CatalogKind.STORY)
        val STORY_DUCK = builtIn("story_duck", CatalogKind.STORY)
        val STORY_BIRD = builtIn("story_bird", CatalogKind.STORY)
        val STORY_FRIEND = builtIn("story_friend", CatalogKind.STORY)
        val STORY_MOON = builtIn("story_moon", CatalogKind.STORY)
        val STORY_CLEAN = builtIn("story_clean", CatalogKind.STORY)

        val COLOR_FISH = builtIn("color_fish", CatalogKind.COLORING)
        val COLOR_HOUSE = builtIn("color_house", CatalogKind.COLORING)
        val COLOR_CAR = builtIn("color_car", CatalogKind.COLORING)
        val COLOR_FLOWER = builtIn("color_flower", CatalogKind.COLORING)
        val COLOR_BUTTERFLY = builtIn("color_butterfly", CatalogKind.COLORING)
        val COLOR_ROCKET = builtIn("color_rocket", CatalogKind.COLORING)
        val DRAWING = builtIn("drawing", CatalogKind.STUDIO)
        val GALLERY = builtIn("gallery", CatalogKind.STUDIO)

        val VIDEO_COUNT = builtIn("video_count", CatalogKind.VIDEO)
        val VIDEO_ALPHABET = builtIn("video_alphabet", CatalogKind.VIDEO)
        val VIDEO_COLORS = builtIn("video_colors", CatalogKind.VIDEO)
        val VIDEO_ANIMALS = builtIn("video_animals", CatalogKind.VIDEO)
        val VIDEO_WASH_HANDS = builtIn("video_wash_hands", CatalogKind.VIDEO)
        val VIDEO_BEDTIME = builtIn("video_bedtime", CatalogKind.VIDEO)

        val MOVE_WARMUP = builtIn("move_warmup", CatalogKind.MOVE)
        val MOVE_DANCE = builtIn("move_dance", CatalogKind.MOVE)
        val MOVE_ANIMALS = builtIn("move_animals", CatalogKind.MOVE)
        val MOVE_FOLLOW = builtIn("move_follow", CatalogKind.MOVE)
        val MOVE_TOGETHER = builtIn("move_together", CatalogKind.MOVE)

        val TIDY_TOYS = builtIn("tidy_toys", CatalogKind.HABIT)
        val BRUSH_TEETH = builtIn("brush_teeth", CatalogKind.HABIT)
        val WASH_HANDS = builtIn("wash_hands", CatalogKind.HABIT)
        val MAKE_BED = builtIn("make_bed", CatalogKind.HABIT)
        val SHARE = builtIn("share", CatalogKind.HABIT)
        val THANK_YOU = builtIn("thank_you", CatalogKind.HABIT)
        val POLITE_WORDS = builtIn("polite_words", CatalogKind.HABIT)
        val ROUTINE = builtIn("routine", CatalogKind.HABIT)

        fun cloudVideo(contentId: String) = CatalogId(CLOUD_PREFIX + contentId, CatalogKind.VIDEO)

        fun fromKey(key: String): CatalogId? = when {
            key.startsWith(CLOUD_PREFIX) -> CatalogId(key, CatalogKind.VIDEO)
            else -> all.find { it.key == key }
        }

        private fun builtIn(key: String, kind: CatalogKind) = CatalogId(key, kind).also(all::add)
    }
}

data class CatalogItem(
    val id: CatalogId,
    val ageGroups: Set<AgeGroup> = AgeGroup.entries.toSet(),
    val cloud: Cloud? = null,
) {
    /** Tampilan isi dari cloud. [language] null berarti cocok untuk semua bahasa. */
    data class Cloud(val title: String, val language: LearningLanguage?, val thumbnailFile: String?)
}

/** [progress] 0..1 atau null bila belum pernah dibuka. [stars] adalah berapa kali diselesaikan. */
data class CatalogCard(
    val item: CatalogItem,
    val progress: Float? = null,
    val stars: Int = 0,
    val isDoneToday: Boolean = false,
    val lastPlayedAt: Long? = null,
)

enum class RowKind {
    SECTION, CONTINUE, TOPIC, MORE_TOPICS, GUESSING_GAME, MATCHING_GAME, STORY, CALM_STORY,
    COLORING, STUDIO, FAVORITE_VIDEO, PICKED_VIDEO, LEARNING_VIDEO, CALM_VIDEO, MOVE, HABIT,
}

data class CatalogRow(
    val kind: RowKind,
    val cards: List<CatalogCard>,
)
