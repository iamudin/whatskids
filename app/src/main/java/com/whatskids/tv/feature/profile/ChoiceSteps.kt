package com.whatskids.tv.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.WkPictureCard
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsColors
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.feature.common.visuals

@Composable
internal fun AvatarStep(selected: Avatar?, onSelect: (Avatar) -> Unit) {
    val initial = selected ?: Avatar.entries.first()
    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
        Avatar.entries.forEach { avatar ->
            val visuals = avatar.visuals()
            WkPictureCard(
                label = stringResource(visuals.titleRes),
                illustration = visuals.illustrationRes,
                color = visuals.color,
                onClick = { onSelect(avatar) },
                illustrationSize = 96.dp,
                labelStyle = MaterialTheme.typography.titleSmall,
                modifier = Modifier
                    .size(width = 128.dp, height = 168.dp)
                    .optionFocus(avatar.key, isInitial = avatar == initial),
            )
        }
    }
}

@Composable
internal fun AgeStep(selected: AgeGroup?, onSelect: (AgeGroup) -> Unit) {
    val initial = selected ?: AgeGroup.entries.first()
    Row(horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge * 2)) {
        AgeGroup.entries.forEach { age ->
            val visuals = age.visuals()
            WkPictureCard(
                label = stringResource(visuals.titleRes),
                illustration = visuals.illustrationRes,
                color = visuals.color,
                onClick = { onSelect(age) },
                illustrationSize = 144.dp,
                labelStyle = MaterialTheme.typography.headlineSmall,
                modifier = Modifier
                    .size(width = 260.dp, height = 236.dp)
                    .optionFocus(age.key, isInitial = age == initial),
            )
        }
    }
}

@Composable
internal fun LanguageStep(uiState: AddProfileUiState, onSelect: (LearningLanguage) -> Unit) {
    val initial = uiState.language ?: LearningLanguage.INDONESIAN
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge * 2)) {
            LearningLanguage.entries.forEach { language ->
                LanguageCard(
                    language = language,
                    onClick = { onSelect(language) },
                    modifier = Modifier.optionFocus(language.key, isInitial = language == initial),
                )
            }
        }
        if (uiState.message == AddProfileMessage.SAVE_FAILED) {
            Text(
                text = stringResource(R.string.add_profile_save_failed),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun LanguageCard(language: LearningLanguage, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val isIndonesian = language == LearningLanguage.INDONESIAN
    val sample = if (isIndonesian) R.string.language_sample_indonesian else R.string.language_sample_english
    val name = if (isIndonesian) R.string.language_indonesian else R.string.language_english
    WkFocusSurface(
        onClick = onClick,
        containerColor = if (isIndonesian) WhatsKidsColors.Coral else WhatsKidsColors.Sky,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.size(width = 280.dp, height = 200.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceSmall, Alignment.CenterVertically),
        ) {
            Text(text = stringResource(sample), style = MaterialTheme.typography.displayLarge)
            Text(text = stringResource(name), style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** Pilihan yang sudah pernah diambil mendapat fokus lagi ketika anak kembali ke langkah ini. */
@Composable
private fun Modifier.optionFocus(key: String, isInitial: Boolean): Modifier =
    testTag(AddProfileTestTags.option(key))
        .focusRequester(rememberInitialFocusRequester(requestFocus = isInitial))
