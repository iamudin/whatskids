package com.whatskids.tv.feature.parental

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.ProfileRules
import com.whatskids.tv.feature.common.visuals

private const val SECTIONS_PER_ROW = 3

@Composable
internal fun SectionChoices(report: ChildReport, onToggle: (CatalogId) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium)) {
        Text(
            stringResource(R.string.parent_content_body, report.child.nickname),
            style = MaterialTheme.typography.bodyLarge,
        )
        CatalogId.entries.filter { it.kind == CatalogKind.SECTION }.chunked(SECTIONS_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                row.forEach { SectionCard(it, isShown = it !in report.settings.hiddenSections) { onToggle(it) } }
            }
        }
    }
}

@Composable
private fun SectionCard(section: CatalogId, isShown: Boolean, onClick: () -> Unit) {
    val visuals = section.visuals()
    WkFocusSurface(
        onClick = onClick,
        containerColor = if (isShown) visuals.color else MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.medium,
        focusedScale = 1.05f,
        modifier = Modifier
            .size(width = 178.dp, height = 144.dp)
            .testTag(ParentTestTags.section(section.key))
            .semantics { selected = isShown },
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        ) {
            Image(painterResource(visuals.illustrationRes), null, Modifier.size(60.dp))
            Text(stringResource(visuals.titleRes), style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(if (isShown) R.string.parent_section_shown else R.string.parent_section_hidden),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
internal fun ProfilePage(child: ChildProfile, childCount: Int, viewModel: ParentViewModel) {
    val avatar = child.avatar.visuals()
    Column(verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(painterResource(avatar.illustrationRes), null, Modifier.size(112.dp))
            Column {
                Text(child.nickname, style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(child.ageGroup.visuals().titleRes), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.parent_learning_language, stringResource(child.language.nameRes())),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium)) {
            WkButton(
                text = stringResource(R.string.parent_edit),
                onClick = { viewModel.onOverlay(ParentOverlay.EditChild(child)) },
                modifier = Modifier.testTag(ParentTestTags.EDIT_CHILD),
            )
            WkButton(
                text = stringResource(R.string.parent_delete),
                onClick = { viewModel.onOverlay(ParentOverlay.ConfirmDeleteChild(child)) },
                modifier = Modifier.testTag(ParentTestTags.DELETE_CHILD),
            )
        }
        if (childCount < ProfileRules.MAX_PROFILES) AddChildButton(viewModel)
    }
}

@Composable
internal fun AddChildButton(viewModel: ParentViewModel) = WkButton(
    text = stringResource(R.string.parent_add_child),
    onClick = { viewModel.onOverlay(ParentOverlay.AddChild) },
    modifier = Modifier.testTag(ParentTestTags.ADD_CHILD),
)

@Composable
internal fun LanguagePage(viewModel: ParentViewModel) {
    val current by viewModel.interfaceLanguage.collectAsStateWithLifecycle()
    SettingsText(R.string.parent_language_title, R.string.parent_language_body)
    Row(horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium)) {
        LearningLanguage.entries.forEach { language ->
            ChoiceChip(
                label = stringResource(language.nameRes()),
                isSelected = language == current,
                onClick = { viewModel.onInterfaceLanguage(language) },
                modifier = Modifier.testTag(ParentTestTags.language(language.key)),
            )
        }
    }
}

@Composable
internal fun OfflinePage(viewModel: ParentViewModel) {
    val mayDownload by viewModel.mayDownloadVideos.collectAsStateWithLifecycle()
    SettingsText(R.string.parent_offline_title, R.string.parent_offline_body)
    if (viewModel.isAccountAvailable) {
        ChoiceChip(
            label = stringResource(R.string.parent_offline_download),
            isSelected = mayDownload,
            onClick = viewModel::onToggleDownloads,
            modifier = Modifier.padding(start = 8.dp).testTag(ParentTestTags.DOWNLOADS),
        )
    } else {
        Text(stringResource(R.string.parent_offline_unavailable), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun PinPage(onChangePin: () -> Unit) {
    SettingsText(R.string.parent_pin_title, R.string.parent_pin_body)
    WkButton(
        text = stringResource(R.string.parent_pin_change),
        onClick = onChangePin,
        modifier = Modifier.testTag(ParentTestTags.CHANGE_PIN),
    )
}

@Composable
internal fun SettingsText(title: Int, body: Int) {
    Text(stringResource(title), style = MaterialTheme.typography.headlineSmall)
    Text(stringResource(body), style = MaterialTheme.typography.bodyLarge)
}

private fun LearningLanguage.nameRes(): Int = when (this) {
    LearningLanguage.INDONESIAN -> R.string.language_indonesian
    LearningLanguage.ENGLISH -> R.string.language_english
}
