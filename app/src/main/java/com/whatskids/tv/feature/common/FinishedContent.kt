package com.whatskids.tv.feature.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.whatskids.tv.core.designsystem.component.WkMessageWithAction
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.CatalogId

private const val STAR_COUNT = 3

/** Setiap anak yang sampai di sini mendapat tiga bintang, berapa pun percobaannya. */
@Composable
internal fun FinishedContent(
    activity: CatalogId,
    nickname: String,
    onPlayAgain: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge * 2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_bimo),
            contentDescription = stringResource(R.string.bimo_description),
            modifier = Modifier.height(320.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceSmall)) {
            Row(horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceSmall)) {
                repeat(STAR_COUNT) {
                    Image(painterResource(R.drawable.ic_shape_star), null, Modifier.size(72.dp))
                }
            }
            Text(
                text = stringResource(R.string.lesson_finished_title, nickname),
                style = MaterialTheme.typography.displayMedium,
            )
            Text(
                text = stringResource(
                    R.string.lesson_finished_body,
                    title ?: stringResource(activity.visuals().titleRes),
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
            Row(
                modifier = Modifier.padding(top = WhatsKidsDimens.SpaceLarge),
                horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
            ) {
                WkButton(
                    text = stringResource(R.string.lesson_done),
                    onClick = onClose,
                    modifier = Modifier
                        .testTag(ActivityTestTags.DONE)
                        .focusRequester(rememberInitialFocusRequester()),
                )
                WkButton(
                    text = stringResource(R.string.lesson_again),
                    onClick = onPlayAgain,
                    modifier = Modifier.testTag(ActivityTestTags.AGAIN),
                )
            }
        }
    }
}

/** Aktivitas yang tidak dikenali, misalnya karena profilnya sudah dihapus. */
@Composable
internal fun ActivityNotFound(onClose: () -> Unit, modifier: Modifier = Modifier) {
    WkMessageWithAction(
        text = stringResource(R.string.browse_error),
        action = stringResource(R.string.action_back),
        onAction = onClose,
        actionTag = ActivityTestTags.DONE,
        modifier = modifier,
    )
}

object ActivityTestTags {
    const val AGAIN = "activity_again"
    const val DONE = "activity_done"
}
