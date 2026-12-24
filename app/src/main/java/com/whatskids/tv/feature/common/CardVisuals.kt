package com.whatskids.tv.feature.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.theme.WhatsKidsColors
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.CatalogId

/** Pemetaan model domain ke tampilannya, supaya domain tidak bergantung pada resource Android. */
data class CardVisuals(
    @param:StringRes val titleRes: Int,
    @param:DrawableRes val illustrationRes: Int,
    val color: Color,
)

fun CatalogId.visuals(): CardVisuals = when (this) {
    CatalogId.LEARNING ->
        CardVisuals(R.string.section_learning, R.drawable.ic_section_learning, WhatsKidsColors.Sunny)
    CatalogId.GAMES ->
        CardVisuals(R.string.section_games, R.drawable.ic_section_games, WhatsKidsColors.Coral)
    CatalogId.CINEMA ->
        CardVisuals(R.string.section_cinema, R.drawable.ic_section_cinema, WhatsKidsColors.Sky)
    CatalogId.STORIES ->
        CardVisuals(R.string.section_stories, R.drawable.ic_section_stories, WhatsKidsColors.Lavender)
    CatalogId.CREATIVE ->
        CardVisuals(R.string.section_creative, R.drawable.ic_section_creative, WhatsKidsColors.Pink)
    CatalogId.ACTIVITIES ->
        CardVisuals(R.string.section_activities, R.drawable.ic_section_activities, WhatsKidsColors.Mint)
    CatalogId.COLORS ->
        CardVisuals(R.string.topic_colors, R.drawable.ic_topic_colors, WhatsKidsColors.Lavender)
    CatalogId.SHAPES ->
        CardVisuals(R.string.topic_shapes, R.drawable.ic_topic_shapes, WhatsKidsColors.Pink)
    CatalogId.SOUNDS ->
        CardVisuals(R.string.topic_sounds, R.drawable.ic_topic_sounds, WhatsKidsColors.Mint)
    CatalogId.ANIMALS ->
        CardVisuals(R.string.topic_animals, R.drawable.ic_topic_animals, WhatsKidsColors.Sunny)
    CatalogId.OBJECTS ->
        CardVisuals(R.string.topic_objects, R.drawable.ic_topic_objects, WhatsKidsColors.Sky)
    CatalogId.BODY ->
        CardVisuals(R.string.topic_body, R.drawable.ic_pic_hand, WhatsKidsColors.Mint)
    CatalogId.VEHICLES ->
        CardVisuals(R.string.topic_vehicles, R.drawable.ic_pic_car, WhatsKidsColors.Lavender)
    CatalogId.LETTERS ->
        CardVisuals(R.string.topic_letters, R.drawable.ic_section_learning, WhatsKidsColors.Pink)
    CatalogId.NUMBERS ->
        CardVisuals(R.string.topic_numbers, R.drawable.ic_topic_numbers, WhatsKidsColors.Sunny)
    CatalogId.COUNTING ->
        CardVisuals(R.string.topic_counting, R.drawable.ic_topic_counting, WhatsKidsColors.Lavender)
    CatalogId.BASIC_LANGUAGE ->
        CardVisuals(R.string.topic_basic_language, R.drawable.ic_topic_language, WhatsKidsColors.Sky)
    CatalogId.GUESS_PICTURE ->
        CardVisuals(R.string.game_guess_picture, R.drawable.ic_game_guess_picture, WhatsKidsColors.Sky)
    CatalogId.GUESS_SOUND ->
        CardVisuals(R.string.game_guess_sound, R.drawable.ic_game_guess_sound, WhatsKidsColors.Mint)
    CatalogId.PICK_PICTURE ->
        CardVisuals(R.string.game_pick_picture, R.drawable.ic_game_pick_picture, WhatsKidsColors.Lavender)
    CatalogId.COUNT_OBJECTS ->
        CardVisuals(R.string.game_count_objects, R.drawable.ic_topic_counting, WhatsKidsColors.Coral)
    CatalogId.MATCH_COLOR ->
        CardVisuals(R.string.game_match_color, R.drawable.ic_game_match_color, WhatsKidsColors.Mint)
    CatalogId.MATCH_SHAPE ->
        CardVisuals(R.string.game_match_shape, R.drawable.ic_game_match_shape, WhatsKidsColors.Sunny)
    CatalogId.PUZZLE ->
        CardVisuals(R.string.game_puzzle, R.drawable.ic_topic_puzzle, WhatsKidsColors.Coral)
    CatalogId.SORT_OBJECTS ->
        CardVisuals(R.string.game_sort_objects, R.drawable.ic_game_sort, WhatsKidsColors.Pink)
    CatalogId.STORY_RABBIT ->
        CardVisuals(R.string.story_rabbit, R.drawable.ic_story_carrot, WhatsKidsColors.Mint)
    CatalogId.STORY_DUCK ->
        CardVisuals(R.string.story_duck, R.drawable.ic_story_duck, WhatsKidsColors.Sky)
    CatalogId.STORY_BIRD ->
        CardVisuals(R.string.story_bird, R.drawable.ic_story_bird, WhatsKidsColors.Sunny)
    CatalogId.STORY_FRIEND ->
        CardVisuals(R.string.story_friend, R.drawable.ic_story_friend, WhatsKidsColors.Pink)
    CatalogId.STORY_MOON ->
        CardVisuals(R.string.story_moon, R.drawable.ic_story_moon, WhatsKidsColors.Lavender)
    CatalogId.STORY_CLEAN ->
        CardVisuals(R.string.story_clean, R.drawable.ic_story_clean, WhatsKidsColors.Coral)
    CatalogId.COLOR_FISH ->
        CardVisuals(R.string.color_fish, R.drawable.ic_color_fish, WhatsKidsColors.Sky)
    CatalogId.COLOR_HOUSE ->
        CardVisuals(R.string.color_house, R.drawable.ic_color_house, WhatsKidsColors.Mint)
    CatalogId.COLOR_CAR ->
        CardVisuals(R.string.color_car, R.drawable.ic_color_car, WhatsKidsColors.Sunny)
    CatalogId.COLOR_FLOWER ->
        CardVisuals(R.string.color_flower, R.drawable.ic_color_flower, WhatsKidsColors.Lavender)
    CatalogId.COLOR_BUTTERFLY ->
        CardVisuals(R.string.color_butterfly, R.drawable.ic_color_butterfly, WhatsKidsColors.Pink)
    CatalogId.COLOR_ROCKET ->
        CardVisuals(R.string.color_rocket, R.drawable.ic_color_rocket, WhatsKidsColors.Coral)
    CatalogId.PATTERN ->
        CardVisuals(R.string.game_pattern, R.drawable.ic_create_pattern, WhatsKidsColors.Sky)
    CatalogId.DRAWING ->
        CardVisuals(R.string.studio_drawing, R.drawable.ic_create_drawing, WhatsKidsColors.Coral)
    CatalogId.GALLERY ->
        CardVisuals(R.string.studio_gallery, R.drawable.ic_create_gallery, WhatsKidsColors.Sunny)
    CatalogId.VIDEO_COUNT ->
        CardVisuals(R.string.video_count, R.drawable.ic_topic_counting, WhatsKidsColors.Sunny)
    CatalogId.VIDEO_ALPHABET ->
        CardVisuals(R.string.video_alphabet, R.drawable.ic_section_learning, WhatsKidsColors.Sky)
    CatalogId.VIDEO_COLORS ->
        CardVisuals(R.string.video_colors, R.drawable.ic_topic_colors, WhatsKidsColors.Lavender)
    CatalogId.VIDEO_ANIMALS ->
        CardVisuals(R.string.video_animals, R.drawable.ic_pic_lion, WhatsKidsColors.Mint)
    CatalogId.VIDEO_WASH_HANDS ->
        CardVisuals(R.string.video_wash_hands, R.drawable.ic_habit_wash_hands, WhatsKidsColors.Coral)
    CatalogId.VIDEO_BEDTIME ->
        CardVisuals(R.string.video_bedtime, R.drawable.ic_section_stories, WhatsKidsColors.Lavender)
    CatalogId.MOVE_WARMUP ->
        CardVisuals(R.string.move_warmup, R.drawable.pose_arms_up, WhatsKidsColors.Sunny)
    CatalogId.MOVE_DANCE ->
        CardVisuals(R.string.move_dance, R.drawable.pose_lean_left, WhatsKidsColors.Pink)
    CatalogId.MOVE_ANIMALS ->
        CardVisuals(R.string.move_animals, R.drawable.ic_avatar_frog, WhatsKidsColors.Mint)
    CatalogId.MOVE_FOLLOW ->
        CardVisuals(R.string.move_follow, R.drawable.pose_clap, WhatsKidsColors.Sky)
    CatalogId.MOVE_TOGETHER ->
        CardVisuals(R.string.move_together, R.drawable.pose_arms_side, WhatsKidsColors.Lavender)
    CatalogId.TIDY_TOYS ->
        CardVisuals(R.string.habit_tidy_toys, R.drawable.ic_habit_tidy_toys, WhatsKidsColors.Mint)
    CatalogId.BRUSH_TEETH ->
        CardVisuals(R.string.habit_brush_teeth, R.drawable.ic_habit_brush_teeth, WhatsKidsColors.Lavender)
    CatalogId.WASH_HANDS ->
        CardVisuals(R.string.habit_wash_hands, R.drawable.ic_habit_wash_hands, WhatsKidsColors.Coral)
    CatalogId.MAKE_BED ->
        CardVisuals(R.string.habit_make_bed, R.drawable.ic_habit_make_bed, WhatsKidsColors.Sky)
    CatalogId.SHARE ->
        CardVisuals(R.string.habit_share, R.drawable.ic_habit_share, WhatsKidsColors.Sunny)
    CatalogId.THANK_YOU ->
        CardVisuals(R.string.habit_thank_you, R.drawable.ic_habit_thank_you, WhatsKidsColors.Mint)
    CatalogId.POLITE_WORDS ->
        CardVisuals(R.string.habit_polite_words, R.drawable.ic_habit_polite_words, WhatsKidsColors.Pink)
    CatalogId.ROUTINE ->
        CardVisuals(R.string.habit_routine, R.drawable.ic_habit_routine, WhatsKidsColors.Sky)
    // Video cloud membawa judul dan gambarnya sendiri; ini hanya pengganti sebelum gambarnya terunduh.
    else ->
        CardVisuals(R.string.section_cinema, R.drawable.ic_section_cinema, WhatsKidsColors.Sky)
}

fun Avatar.visuals(): CardVisuals = when (this) {
    Avatar.CAT ->
        CardVisuals(R.string.avatar_cat, R.drawable.ic_avatar_cat, WhatsKidsColors.Sky)
    Avatar.RABBIT ->
        CardVisuals(R.string.avatar_rabbit, R.drawable.ic_avatar_rabbit, WhatsKidsColors.Coral)
    Avatar.PANDA ->
        CardVisuals(R.string.avatar_panda, R.drawable.ic_avatar_panda, WhatsKidsColors.Mint)
    Avatar.FOX ->
        CardVisuals(R.string.avatar_fox, R.drawable.ic_avatar_fox, WhatsKidsColors.Sunny)
    Avatar.FROG ->
        CardVisuals(R.string.avatar_frog, R.drawable.ic_avatar_frog, WhatsKidsColors.Lavender)
    Avatar.CHICK ->
        CardVisuals(R.string.avatar_chick, R.drawable.ic_avatar_chick, WhatsKidsColors.Pink)
}

fun AgeGroup.visuals(): CardVisuals = when (this) {
    AgeGroup.TWO_TO_THREE ->
        CardVisuals(R.string.age_two_to_three, R.drawable.ic_age_young, WhatsKidsColors.Mint)
    AgeGroup.FOUR_TO_FIVE ->
        CardVisuals(R.string.age_four_to_five, R.drawable.ic_age_older, WhatsKidsColors.Lavender)
}
