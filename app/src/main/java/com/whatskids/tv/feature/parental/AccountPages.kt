package com.whatskids.tv.feature.parental

import android.text.format.DateUtils
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.ParentAccount
import com.whatskids.tv.domain.model.SyncStatus

private val PrivacyPoints = listOf(
    R.string.privacy_device,
    R.string.privacy_account,
    R.string.privacy_none,
    R.string.privacy_delete,
)

@Composable
internal fun AccountPage(viewModel: ParentViewModel) {
    val account by viewModel.account.collectAsStateWithLifecycle()
    val open = { form: AccountForm -> viewModel.onOverlay(ParentOverlay.Account(form)) }
    val current = account
    when {
        !viewModel.isAccountAvailable ->
            SettingsText(R.string.account_title, R.string.account_unavailable)
        current == null -> SignedOutContent(open)
        else -> SignedInContent(current, viewModel, open)
    }
    WkButton(
        text = stringResource(R.string.privacy_title),
        onClick = { viewModel.onOverlay(ParentOverlay.Privacy) },
        modifier = Modifier.testTag(ParentTestTags.PRIVACY),
    )
}

/** Ringkasan yang harus selalu sama dengan docs/kebijakan-privasi.md. */
@Composable
internal fun PrivacyScreen(onClose: () -> Unit) {
    WkScreen {
        Column(
            modifier = Modifier.align(Alignment.Center).widthIn(max = 780.dp),
            verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
        ) {
            Text(stringResource(R.string.privacy_title), style = MaterialTheme.typography.headlineLarge)
            PrivacyPoints.forEach { Text(stringResource(it), style = MaterialTheme.typography.bodyLarge) }
            WkButton(
                text = stringResource(R.string.action_back),
                onClick = onClose,
                modifier = Modifier.testTag(ParentTestTags.CANCEL).focusRequester(rememberInitialFocusRequester()),
            )
        }
    }
}

@Composable
private fun SignedOutContent(open: (AccountForm) -> Unit) {
    SettingsText(R.string.account_title, R.string.account_body)
    Row(horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium)) {
        FormButton(R.string.account_sign_in, AccountForm.SIGN_IN, open)
        FormButton(R.string.account_register, AccountForm.REGISTER, open)
    }
    FormButton(R.string.account_forgot, AccountForm.RESET_PASSWORD, open)
}

@Composable
private fun SignedInContent(account: ParentAccount, viewModel: ParentViewModel, open: (AccountForm) -> Unit) {
    Text(stringResource(R.string.account_title), style = MaterialTheme.typography.headlineSmall)
    Text(account.email, style = MaterialTheme.typography.titleLarge)
    viewModel.syncStatus?.let { flow ->
        val status by flow.collectAsStateWithLifecycle()
        Text(syncText(status), style = MaterialTheme.typography.bodyLarge)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium)) {
        WkButton(
            text = stringResource(R.string.account_sign_out),
            onClick = { viewModel.onOverlay(ParentOverlay.ConfirmSignOut) },
            modifier = Modifier.testTag(AccountTestTags.SIGN_OUT),
        )
        FormButton(R.string.account_delete, AccountForm.DELETE_ACCOUNT, open)
    }
}

@Composable
private fun syncText(status: SyncStatus): String {
    val time = status.lastSuccessAt?.let { DateUtils.formatDateTime(LocalContext.current, it, DateUtils.FORMAT_SHOW_TIME) }
    return when {
        status.hasFailed && time != null -> stringResource(R.string.sync_failed_since, time)
        status.hasFailed -> stringResource(R.string.sync_failed)
        time != null -> stringResource(R.string.sync_done, time)
        else -> stringResource(R.string.sync_waiting)
    }
}

@Composable
private fun FormButton(@StringRes text: Int, form: AccountForm, open: (AccountForm) -> Unit) = WkButton(
    text = stringResource(text),
    onClick = { open(form) },
    modifier = Modifier.testTag(ParentTestTags.account(form)),
)

@Composable
internal fun AccountFormContent(overlay: ParentOverlay.Account, onSubmit: (String, String) -> Unit) {
    val (title, body, submit) = when (overlay.form) {
        AccountForm.SIGN_IN ->
            Triple(R.string.account_sign_in, R.string.account_sign_in_body, R.string.account_sign_in)
        AccountForm.REGISTER ->
            Triple(R.string.account_register, R.string.account_register_body, R.string.account_register)
        AccountForm.RESET_PASSWORD ->
            Triple(R.string.account_forgot, R.string.account_reset_body, R.string.account_reset_send)
        AccountForm.DELETE_ACCOUNT ->
            Triple(R.string.account_delete, R.string.account_delete_body, R.string.account_delete_confirm)
    }
    CredentialForm(
        text = CredentialText(stringResource(title), stringResource(body), stringResource(submit)),
        fields = CredentialFields(
            hasEmail = overlay.form != AccountForm.DELETE_ACCOUNT,
            hasPassword = overlay.form != AccountForm.RESET_PASSWORD,
        ),
        isBusy = overlay.isBusy,
        problem = overlay.problem,
        onSubmit = onSubmit,
    )
}

object AccountTestTags {
    const val SIGN_OUT = "account_sign_out"
}
