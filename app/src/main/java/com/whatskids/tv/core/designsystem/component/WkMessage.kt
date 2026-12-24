package com.whatskids.tv.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens

/** Dipakai untuk empty state dan error state: Bimo dengan satu kalimat pendek. */
@Composable
fun WkMessage(
    text: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_bimo),
            contentDescription = stringResource(R.string.bimo_description),
            modifier = Modifier.height(160.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
    }
}

/** Pesan dengan satu tombol yang langsung fokus, supaya layar error selalu punya jalan keluar. */
@Composable
fun WkMessageWithAction(
    text: String,
    action: String,
    onAction: () -> Unit,
    actionTag: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
    ) {
        WkMessage(text)
        WkButton(
            text = action,
            onClick = onAction,
            modifier = Modifier
                .testTag(actionTag)
                .focusRequester(rememberInitialFocusRequester()),
        )
    }
}
