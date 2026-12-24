package com.whatskids.tv.feature.parental

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.WkMessageWithAction
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.PinRules

/** Menampilkan [content] hanya setelah PIN benar. */
@Composable
fun ParentGate(viewModel: PinViewModel, onBack: () -> Unit, content: @Composable () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activity: Activity? = LocalActivity.current
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        // Mengganti bahasa memuat ulang layar; itu bukan meninggalkan aplikasi.
        if (activity?.isChangingConfigurations != true) viewModel.lock()
    }

    when (val state = uiState) {
        PinUiState.Unlocked -> content()
        is PinUiState.Recover -> {
            BackHandler { viewModel.onBack() }
            RecoverContent(state, viewModel)
        }
        else -> {
            BackHandler { if (!viewModel.onBack()) onBack() }
            PinPad(state, viewModel)
        }
    }
}

@Composable
private fun PinPad(state: PinUiState, viewModel: PinViewModel) {
    WkScreen {
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                // Remote dengan tombol angka bisa langsung dipakai.
                .onPreviewKeyEvent { event ->
                    val digit = event.utf16CodePoint.toChar().takeIf { it in '0'..'9' }
                    if (digit != null && event.type == KeyEventType.KeyDown) viewModel.onDigit(digit.digitToInt())
                    digit != null
                },
            horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge * 3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.width(400.dp),
                verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
            ) {
                Text(pinTitle(state), style = MaterialTheme.typography.headlineLarge)
                Text(pinBody(state), style = MaterialTheme.typography.bodyLarge)
                if (state is PinUiState.AdultCheck) {
                    Text(
                        text = stringResource(R.string.pin_question, state.a, state.b),
                        style = MaterialTheme.typography.displayMedium,
                        modifier = Modifier.testTag(PinTestTags.QUESTION),
                    )
                } else {
                    PinDots(state.typedCount)
                }
                // Tinggi tetap supaya tombol tidak bergeser ketika pesan muncul.
                Box(Modifier.height(56.dp)) {
                    pinProblem(state)?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    }
                }
                if (state is PinUiState.Enter) {
                    WkButton(
                        text = stringResource(R.string.pin_forgot),
                        onClick = viewModel::onForgotPin,
                        modifier = Modifier.testTag(PinTestTags.FORGOT),
                    )
                }
            }
            NumberPad(onDigit = viewModel::onDigit, onBackspace = viewModel::onBackspace)
        }
    }
}

@Composable
private fun PinDots(typedCount: Int) {
    val description = stringResource(R.string.pin_typed, typedCount, PinRules.LENGTH)
    val color = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
    ) {
        repeat(PinRules.LENGTH) { index ->
            val fill = if (index < typedCount) color else MaterialTheme.colorScheme.surface
            Box(Modifier.size(28.dp).background(fill, CircleShape).border(3.dp, color, CircleShape))
        }
    }
}

@Composable
private fun NumberPad(onDigit: (Int) -> Unit, onBackspace: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        listOf(1..3, 4..6, 7..9).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { DigitKey(it, onDigit) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(80.dp))
            DigitKey(0, onDigit)
            val label = stringResource(R.string.key_delete)
            WkFocusSurface(
                onClick = onBackspace,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .size(80.dp)
                    .testTag(PinTestTags.DELETE)
                    .semantics { contentDescription = label },
            ) {
                Image(painterResource(R.drawable.ic_backspace), null, Modifier.size(36.dp).align(Alignment.Center))
            }
        }
    }
}

@Composable
private fun DigitKey(digit: Int, onDigit: (Int) -> Unit) {
    WkFocusSurface(
        onClick = { onDigit(digit) },
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .size(80.dp)
            .testTag(PinTestTags.digit(digit))
            .focusRequester(rememberInitialFocusRequester(requestFocus = digit == 5)),
    ) {
        Text(digit.toString(), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.align(Alignment.Center))
    }
}

@Composable
private fun RecoverContent(state: PinUiState.Recover, viewModel: PinViewModel) {
    if (state.hasAccount) {
        CredentialForm(
            text = CredentialText(
                title = stringResource(R.string.pin_recover_title),
                body = stringResource(R.string.pin_recover_account),
                submit = stringResource(R.string.action_continue),
            ),
            fields = CredentialFields(hasEmail = false),
            isBusy = state.isBusy,
            problem = state.accountProblem,
            onSubmit = { _, password -> viewModel.onAccountPassword(password) },
        )
    } else {
        WkScreen {
            WkMessageWithAction(
                text = stringResource(R.string.pin_recover_no_account),
                action = stringResource(R.string.action_back),
                onAction = { viewModel.onBack() },
                actionTag = PinTestTags.RECOVER_BACK,
                modifier = Modifier.align(Alignment.Center).width(680.dp).padding(WhatsKidsDimens.SpaceMedium),
            )
        }
    }
}

@Composable
private fun pinTitle(state: PinUiState): String = stringResource(
    when {
        state is PinUiState.AdultCheck -> R.string.pin_adult_title
        state is PinUiState.Create && state.isRepeating -> R.string.pin_repeat_title
        state is PinUiState.Create -> R.string.pin_create_title
        else -> R.string.pin_enter_title
    },
)

@Composable
private fun pinBody(state: PinUiState): String = stringResource(
    when (state) {
        is PinUiState.AdultCheck -> R.string.pin_adult_body
        is PinUiState.Create -> R.string.pin_create_body
        else -> R.string.pin_enter_body
    },
)

@Composable
private fun pinProblem(state: PinUiState): String? {
    if (state is PinUiState.Enter && state.lockedSeconds > 0) {
        return pluralStringResource(R.plurals.pin_locked, state.lockedSeconds, state.lockedSeconds)
    }
    return when (state.problem) {
        PinProblem.WRONG_PIN -> stringResource(R.string.pin_wrong)
        PinProblem.WRONG_ANSWER -> stringResource(R.string.pin_wrong_answer)
        PinProblem.TOO_EASY -> stringResource(R.string.pin_too_easy)
        PinProblem.NOT_THE_SAME -> stringResource(R.string.pin_not_the_same)
        PinProblem.FAILED -> stringResource(R.string.pin_failed)
        null -> null
    }
}

object PinTestTags {
    const val QUESTION = "pin_question"
    const val DELETE = "pin_delete"
    const val FORGOT = "pin_forgot"
    const val RECOVER_BACK = "pin_recover_back"

    fun digit(digit: Int): String = "pin_$digit"
}
