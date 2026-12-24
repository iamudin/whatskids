package com.whatskids.tv.feature.parental

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.StringRes
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.feature.profile.AddProfileScreen
import com.whatskids.tv.feature.profile.AddProfileViewModel

/** Yang dibutuhkan formulir profil di dalam Parent Mode. */
class ProfileFormSource(val profiles: ProfileRepository, val logger: Logger)

@Composable
fun ParentScreen(viewModel: ParentViewModel, profileForm: ProfileFormSource, onChangePin: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ReloadWhenLanguageChanges(viewModel)

    val state = uiState
    if (state == null) {
        WkScreen {}
        return
    }
    BackHandler(enabled = state.overlay != null) { viewModel.onCloseOverlay() }
    when (val overlay = state.overlay) {
        null -> ParentMenu(state, viewModel, onChangePin)
        ParentOverlay.AddChild -> ProfileForm(null, profileForm, viewModel::onProfileSaved)
        is ParentOverlay.EditChild -> ProfileForm(overlay.child, profileForm, viewModel::onProfileSaved)
        is ParentOverlay.ConfirmDeleteChild -> ConfirmScreen(
            title = stringResource(R.string.parent_delete_title, overlay.child.nickname),
            body = stringResource(R.string.parent_delete_body),
            confirm = stringResource(R.string.parent_delete_confirm),
            onConfirm = { viewModel.onDeleteChild(overlay.child) },
            onCancel = viewModel::onCloseOverlay,
        )
        ParentOverlay.ConfirmSignOut -> ConfirmScreen(
            title = stringResource(R.string.account_sign_out_title),
            body = stringResource(R.string.account_sign_out_body),
            confirm = stringResource(R.string.account_sign_out),
            onConfirm = viewModel::onSignOut,
            onCancel = viewModel::onCloseOverlay,
        )
        ParentOverlay.Privacy -> PrivacyScreen(viewModel::onCloseOverlay)
        is ParentOverlay.Account -> AccountFormContent(overlay, viewModel::onSubmitAccount)
    }
}

@Composable
private fun ReloadWhenLanguageChanges(viewModel: ParentViewModel) {
    val languageChanged by viewModel.languageChanged.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    LaunchedEffect(languageChanged) {
        if (languageChanged) {
            viewModel.onLanguageApplied()
            activity?.recreate()
        }
    }
}

@Composable
private fun ProfileForm(child: ChildProfile?, source: ProfileFormSource, onSaved: (Long) -> Unit) {
    // Kunci yang berbeda membuat setiap pembukaan memulai formulir dari data anak itu.
    val form: AddProfileViewModel = viewModel(
        key = "profile-form-${child ?: "new"}",
        factory = AddProfileViewModel.factory(source.profiles, source.logger, child),
    )
    AddProfileScreen(form, onSaved = { id -> onSaved(id) })
}

@Composable
private fun ParentMenu(state: ParentUiState, viewModel: ParentViewModel, onChangePin: () -> Unit) {
    val content = remember { FocusRequester() }
    WkScreen {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = WhatsKidsDimens.SafeHorizontal, vertical = WhatsKidsDimens.SafeVertical),
            horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
        ) {
            Column(Modifier.width(210.dp).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.home_parent_mode), style = MaterialTheme.typography.titleLarge)
                PageList(state.page, viewModel::onPage, content)
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().focusRequester(content).focusGroup(),
                verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
            ) {
                state.notice?.let { Notice(it) }
                PageContent(state, viewModel, onChangePin)
            }
        }
    }
}

/** Halaman mengikuti menu yang sedang fokus; tombol kanan selalu masuk ke pilihan pertama di [content]. */
@Composable
private fun PageList(current: ParentPage, onPage: (ParentPage) -> Unit, content: FocusRequester) {
    Column(modifier = Modifier.focusRestorer(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ParentPage.entries.forEach { page ->
            val isCurrent = page == current
            val colors = MaterialTheme.colorScheme
            WkFocusSurface(
                onClick = { onPage(page) },
                containerColor = if (isCurrent) colors.secondary else colors.surface,
                contentColor = colors.onSurface,
                shape = MaterialTheme.shapes.small,
                onFocused = { onPage(page) },
                focusedScale = 1.04f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .testTag(ParentTestTags.page(page))
                    .semantics { selected = isCurrent }
                    .focusProperties { right = content }
                    .focusRequester(rememberInitialFocusRequester(requestFocus = isCurrent)),
            ) {
                Text(
                    text = stringResource(page.titleRes()),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.align(Alignment.CenterStart).padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun PageContent(state: ParentUiState, viewModel: ParentViewModel, onChangePin: () -> Unit) {
    val report = state.report
    when (state.page) {
        ParentPage.TIME -> ChildPage(state, viewModel) { TimePage(it, viewModel) }
        ParentPage.LEARNING -> ChildPage(state, viewModel) {
            HistoryList(it.activities, stringResource(R.string.parent_learning_empty, it.child.nickname))
        }
        ParentPage.HISTORY -> ChildPage(state, viewModel) {
            HistoryList(it.videos, stringResource(R.string.parent_history_empty, it.child.nickname))
        }
        ParentPage.CONTENT -> ChildPage(state, viewModel) { SectionChoices(it, viewModel::onToggleSection) }
        ParentPage.PROFILE -> ChildPage(state, viewModel) { ProfilePage(it.child, state.children.size, viewModel) }
        ParentPage.LANGUAGE -> LanguagePage(viewModel)
        ParentPage.OFFLINE -> OfflinePage(viewModel)
        ParentPage.ACCOUNT -> AccountPage(viewModel)
        ParentPage.PIN -> PinPage(onChangePin)
    }
    if (report == null && state.page == ParentPage.PROFILE) AddChildButton(viewModel)
}

@Composable
private fun ChildPage(
    state: ParentUiState,
    viewModel: ParentViewModel,
    content: @Composable (ChildReport) -> Unit,
) {
    val report = state.report
    if (report == null) {
        Text(stringResource(R.string.parent_no_children), style = MaterialTheme.typography.bodyLarge)
        return
    }
    if (state.children.size > 1) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            state.children.forEach { child ->
                ChoiceChip(
                    label = child.nickname,
                    isSelected = child.id == report.child.id,
                    onClick = { viewModel.onChild(child.id) },
                    modifier = Modifier.testTag(ParentTestTags.child(child.id)),
                )
            }
        }
    }
    Box { content(report) }
}

@Composable
private fun Notice(notice: ParentNotice) {
    val text = when (notice) {
        ParentNotice.SAVE_FAILED -> R.string.parent_save_failed
        ParentNotice.RESET_EMAIL_SENT -> R.string.account_reset_sent
        ParentNotice.ACCOUNT_DELETED -> R.string.account_deleted
    }
    Text(stringResource(text), style = MaterialTheme.typography.titleSmall)
}

@StringRes
private fun ParentPage.titleRes(): Int = when (this) {
    ParentPage.TIME -> R.string.parent_page_time
    ParentPage.LEARNING -> R.string.parent_page_learning
    ParentPage.HISTORY -> R.string.parent_page_history
    ParentPage.CONTENT -> R.string.parent_page_content
    ParentPage.PROFILE -> R.string.parent_page_profile
    ParentPage.LANGUAGE -> R.string.parent_page_language
    ParentPage.OFFLINE -> R.string.parent_page_offline
    ParentPage.ACCOUNT -> R.string.parent_page_account
    ParentPage.PIN -> R.string.parent_page_pin
}

object ParentTestTags {
    const val EXTRA_TIME = "parent_extra_time"
    const val EDIT_CHILD = "parent_edit_child"
    const val DELETE_CHILD = "parent_delete_child"
    const val ADD_CHILD = "parent_add_child"
    const val DOWNLOADS = "parent_downloads"
    const val PRIVACY = "parent_privacy"
    const val CHANGE_PIN = "parent_change_pin"
    const val CONFIRM = "parent_confirm"
    const val CANCEL = "parent_cancel"

    fun page(page: ParentPage): String = "parent_page_${page.name.lowercase()}"
    fun child(id: Long): String = "parent_child_$id"
    fun limit(minutes: Int?): String = "parent_limit_${minutes ?: 0}"
    fun section(key: String): String = "parent_section_$key"
    fun language(key: String): String = "parent_language_$key"
    fun account(form: AccountForm): String = "parent_account_${form.name.lowercase()}"
}
