package com.whatskids.tv.feature.section

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.theme.WhatsKidsColors
import com.whatskids.tv.domain.model.SectionId

/** Pemetaan bagian ke tampilannya, supaya layer domain tidak bergantung pada resource Android. */
data class SectionVisuals(
    @param:StringRes val titleRes: Int,
    @param:DrawableRes val illustrationRes: Int,
    val color: Color,
)

val SectionId.visuals: SectionVisuals
    get() = when (this) {
        SectionId.LEARNING ->
            SectionVisuals(R.string.section_learning, R.drawable.ic_section_learning, WhatsKidsColors.Sunny)
        SectionId.GAMES ->
            SectionVisuals(R.string.section_games, R.drawable.ic_section_games, WhatsKidsColors.Coral)
        SectionId.CINEMA ->
            SectionVisuals(R.string.section_cinema, R.drawable.ic_section_cinema, WhatsKidsColors.Sky)
        SectionId.STORIES ->
            SectionVisuals(R.string.section_stories, R.drawable.ic_section_stories, WhatsKidsColors.Lavender)
        SectionId.CREATIVE ->
            SectionVisuals(R.string.section_creative, R.drawable.ic_section_creative, WhatsKidsColors.Pink)
        SectionId.ACTIVITIES ->
            SectionVisuals(R.string.section_activities, R.drawable.ic_section_activities, WhatsKidsColors.Mint)
    }
