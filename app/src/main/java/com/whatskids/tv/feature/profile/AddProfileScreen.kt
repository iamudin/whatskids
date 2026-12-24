package com.whatskids.tv.feature.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens

@Composable
fun AddProfileScreen(viewModel: AddProfileViewModel, onSaved: (Long) -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.savedProfileId) { uiState.savedProfileId?.let(onSaved) }
    // Back kembali ke pertanyaan sebelumnya; pada pertanyaan pertama baru keluar dari layar ini.
    BackHandler(enabled = uiState.step != AddProfileStep.NAME) { viewModel.onPreviousStep() }

    WkScreen {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = WhatsKidsDimens.SafeHorizontal,
                    vertical = WhatsKidsDimens.SafeVertical,
                ),
        ) {
            StepHeader(uiState.step)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                when (uiState.step) {
                    AddProfileStep.NAME -> NameStep(uiState, viewModel)
                    AddProfileStep.AVATAR -> AvatarStep(uiState.avatar, viewModel::onAvatar)
                    AddProfileStep.AGE -> AgeStep(uiState.ageGroup, viewModel::onAgeGroup)
                    AddProfileStep.LANGUAGE -> LanguageStep(uiState, viewModel::onLanguage)
                }
            }
        }
    }
}

@Composable
private fun StepHeader(step: AddProfileStep) {
    val title = when (step) {
        AddProfileStep.NAME -> R.string.add_profile_name_title
        AddProfileStep.AVATAR -> R.string.add_profile_avatar_title
        AddProfileStep.AGE -> R.string.add_profile_age_title
        AddProfileStep.LANGUAGE -> R.string.add_profile_language_title
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = stringResource(title), style = MaterialTheme.typography.headlineLarge)
        StepDots(step)
    }
}

@Composable
private fun StepDots(step: AddProfileStep) {
    val total = AddProfileStep.entries.size
    val description = stringResource(R.string.add_profile_step, step.ordinal + 1, total)
    Row(
        modifier = Modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AddProfileStep.entries.forEach { entry ->
            val reached = entry.ordinal <= step.ordinal
            val color = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
            Box(Modifier.size(14.dp).background(color, CircleShape))
        }
    }
}

object AddProfileTestTags {
    const val NEXT = "add_profile_next"
    const val KEY_SPACE = "key_space"
    const val KEY_DELETE = "key_delete"

    fun key(letter: Char): String = "key_$letter"
    fun option(key: String): String = "option_$key"
}
