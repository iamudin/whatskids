package com.whatskids.tv.feature.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens

/** Hanya tampil sebelum ada profil anak. */
@Composable
fun WelcomeScreen(onStart: () -> Unit) {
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
                modifier = Modifier.height(340.dp),
            )
            Column(
                modifier = Modifier.widthIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
            ) {
                Text(
                    text = stringResource(R.string.welcome_title),
                    style = MaterialTheme.typography.displayLarge,
                )
                Text(
                    text = stringResource(R.string.welcome_body),
                    style = MaterialTheme.typography.bodyLarge,
                )
                WkButton(
                    text = stringResource(R.string.welcome_start),
                    onClick = onStart,
                    modifier = Modifier
                        .padding(top = WhatsKidsDimens.SpaceMedium)
                        .testTag(WelcomeTestTags.START)
                        .focusRequester(rememberInitialFocusRequester()),
                )
            }
        }
    }
}

object WelcomeTestTags {
    const val START = "welcome_start"
}
