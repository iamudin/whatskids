package com.whatskids.tv.feature.screentime

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.usecase.ObserveTimeLeftUseCase
import com.whatskids.tv.feature.common.stateInViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

class TimeUpViewModel(profileId: Long, timeLeft: ObserveTimeLeftUseCase) : ViewModel() {

    /** Menjadi true setelah orang tua menambah waktu, melepas batas, atau hari berganti. */
    val mayPlayAgain: StateFlow<Boolean> =
        timeLeft(profileId).map { it == null || it > 0 }.stateInViewModel(this, false)

    companion object {
        fun factory(profileId: Long, timeLeft: ObserveTimeLeftUseCase): ViewModelProvider.Factory =
            viewModelFactory { initializer { TimeUpViewModel(profileId, timeLeft) } }
    }
}

/** Menutup waktu bermain dengan ajakan yang hangat, tanpa hitung mundur atau nada menghukum. */
@Composable
fun TimeUpScreen(
    viewModel: TimeUpViewModel,
    onPlayAgain: () -> Unit,
    onSwitchProfile: () -> Unit,
    onOpenParentMode: () -> Unit,
) {
    val mayPlayAgain by viewModel.mayPlayAgain.collectAsStateWithLifecycle()
    LaunchedEffect(mayPlayAgain) { if (mayPlayAgain) onPlayAgain() }

    WkScreen {
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = WhatsKidsDimens.SafeHorizontal),
            horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge * 2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_bimo),
                contentDescription = stringResource(R.string.bimo_description),
                modifier = Modifier.height(320.dp),
            )
            Column(
                modifier = Modifier.widthIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
            ) {
                Text(stringResource(R.string.time_up_title), style = MaterialTheme.typography.displayMedium)
                Text(stringResource(R.string.time_up_body), style = MaterialTheme.typography.bodyLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium)) {
                    WkButton(
                        text = stringResource(R.string.home_choose_profile),
                        onClick = onSwitchProfile,
                        modifier = Modifier
                            .testTag(TimeUpTestTags.PROFILES)
                            .focusRequester(rememberInitialFocusRequester()),
                    )
                    WkButton(
                        text = stringResource(R.string.home_parent_mode),
                        onClick = onOpenParentMode,
                        modifier = Modifier.testTag(TimeUpTestTags.PARENT),
                    )
                }
            }
        }
    }
}

object TimeUpTestTags {
    const val PROFILES = "time_up_profiles"
    const val PARENT = "time_up_parent"
}
