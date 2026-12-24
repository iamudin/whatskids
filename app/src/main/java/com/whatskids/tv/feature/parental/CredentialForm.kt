package com.whatskids.tv.feature.parental

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.password
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.AccountProblem

private const val MAX_LENGTH = 100

internal data class CredentialText(val title: String, val body: String, val submit: String)

internal data class CredentialFields(val hasEmail: Boolean = true, val hasPassword: Boolean = true)

/**
 * Formulir email dan kata sandi. Isinya memakai remember biasa, bukan rememberSaveable, supaya kata
 * sandi tidak pernah ikut tersimpan oleh sistem.
 */
@Composable
internal fun CredentialForm(
    text: CredentialText,
    fields: CredentialFields,
    isBusy: Boolean,
    problem: AccountProblem?,
    onSubmit: (email: String, password: String) -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordShown by remember { mutableStateOf(false) }
    var isTypingEmail by remember { mutableStateOf(fields.hasEmail) }

    fun edit(change: (String) -> String) {
        if (isBusy) return
        if (isTypingEmail) email = change(email).take(MAX_LENGTH) else password = change(password).take(MAX_LENGTH)
    }

    WkScreen {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = WhatsKidsDimens.SafeHorizontal, vertical = WhatsKidsDimens.SafeVertical),
            horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(text.title, style = MaterialTheme.typography.headlineMedium)
                Text(text.body, style = MaterialTheme.typography.bodyMedium)
                if (fields.hasEmail) {
                    InputField(
                        label = stringResource(R.string.account_email),
                        value = email,
                        isActive = isTypingEmail,
                        onClick = { isTypingEmail = true },
                        modifier = Modifier.testTag(CredentialTestTags.EMAIL),
                    )
                }
                if (fields.hasPassword) {
                    InputField(
                        label = stringResource(R.string.account_password),
                        value = if (isPasswordShown) password else "•".repeat(password.length),
                        isActive = !isTypingEmail,
                        onClick = { isTypingEmail = false },
                        modifier = Modifier.testTag(CredentialTestTags.PASSWORD).semantics { password() },
                    )
                }
                Text(
                    text = if (isBusy) stringResource(R.string.account_busy) else problem?.message().orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isBusy) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.error,
                    modifier = Modifier.height(52.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium)) {
                TextKeyboard(onType = { char -> edit { it + char } }, onBackspace = { edit { it.dropLast(1) } })
                Row(
                    modifier = Modifier.width(483.dp),
                    horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
                ) {
                    val needsPassword = fields.hasPassword && isTypingEmail
                    WkButton(
                        text = if (needsPassword) stringResource(R.string.account_to_password) else text.submit,
                        onClick = {
                            if (needsPassword) isTypingEmail = false else if (!isBusy) onSubmit(email.trim(), password)
                        },
                        modifier = Modifier.testTag(CredentialTestTags.SUBMIT),
                    )
                    if (fields.hasPassword && !isTypingEmail) {
                        WkButton(
                            text = stringResource(
                                if (isPasswordShown) R.string.account_hide_password else R.string.account_show_password,
                            ),
                            onClick = { isPasswordShown = !isPasswordShown },
                            modifier = Modifier.testTag(CredentialTestTags.SHOW),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InputField(
    label: String,
    value: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        WkFocusSurface(
            onClick = onClick,
            containerColor = colors.surface,
            contentColor = colors.onSurface,
            shape = MaterialTheme.shapes.small,
            focusedScale = 1.02f,
            modifier = modifier.fillMaxWidth().height(50.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isActive) Modifier.border(3.dp, colors.secondary, MaterialTheme.shapes.small) else Modifier,
                    )
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                // Bagian akhir yang sedang diketik selalu terlihat.
                Text(
                    text = if (isActive) "$value|" else value,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.StartEllipsis,
                )
            }
        }
    }
}

@Composable
internal fun AccountProblem.message(): String = stringResource(
    when (this) {
        AccountProblem.WRONG_CREDENTIALS -> R.string.account_wrong
        AccountProblem.INVALID_EMAIL -> R.string.account_invalid_email
        AccountProblem.WEAK_PASSWORD -> R.string.account_weak_password
        AccountProblem.EMAIL_IN_USE -> R.string.account_email_in_use
        AccountProblem.TOO_MANY_ATTEMPTS -> R.string.account_too_many
        AccountProblem.NO_NETWORK -> R.string.account_no_network
        AccountProblem.UNKNOWN -> R.string.account_unknown
    },
)

object CredentialTestTags {
    const val EMAIL = "credential_email"
    const val PASSWORD = "credential_password"
    const val SUBMIT = "credential_submit"
    const val SHOW = "credential_show"
}
