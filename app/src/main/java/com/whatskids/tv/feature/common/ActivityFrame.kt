package com.whatskids.tv.feature.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens

/** Kerangka bersama untuk belajar, kuis, dan permainan: judul, posisi, dan info suara. */
@Composable
internal fun ActivityFrame(
    title: String,
    position: String,
    isVoiceMissing: Boolean,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = WhatsKidsDimens.SafeHorizontal, vertical = WhatsKidsDimens.SafeVertical),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineLarge)
            if (isVoiceMissing) {
                Text(
                    text = stringResource(R.string.lesson_voice_missing),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(text = position, style = MaterialTheme.typography.titleLarge)
        }
        content()
    }
}
