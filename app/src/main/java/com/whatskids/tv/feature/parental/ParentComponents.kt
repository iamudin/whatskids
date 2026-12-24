package com.whatskids.tv.feature.parental

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens

/** Pilihan yang aktif diberi tanda centang, bukan hanya warna. */
@Composable
internal fun ChoiceChip(label: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    WkFocusSurface(
        onClick = onClick,
        containerColor = if (isSelected) colors.secondary else colors.surface,
        contentColor = colors.onSurface,
        shape = CircleShape,
        modifier = modifier.semantics { selected = isSelected },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isSelected) Image(painterResource(R.drawable.ic_check), null, Modifier.size(20.dp))
            Text(label, style = MaterialTheme.typography.titleSmall)
        }
    }
}

/** Fokus awal ada di Batal, supaya menekan OK dua kali tidak menghapus apa pun. */
@Composable
internal fun ConfirmScreen(
    title: String,
    body: String,
    confirm: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    WkScreen {
        Column(
            modifier = Modifier.align(Alignment.Center).widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
        ) {
            Text(title, style = MaterialTheme.typography.headlineLarge)
            Text(body, style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge)) {
                WkButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onCancel,
                    modifier = Modifier
                        .testTag(ParentTestTags.CANCEL)
                        .focusRequester(rememberInitialFocusRequester()),
                )
                WkButton(text = confirm, onClick = onConfirm, modifier = Modifier.testTag(ParentTestTags.CONFIRM))
            }
        }
    }
}
