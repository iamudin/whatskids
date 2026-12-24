package com.whatskids.tv.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.FocusMemory
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.theme.WhatsKidsColors
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.feature.common.visuals

@Composable
internal fun HeroBanner(
    section: CatalogId,
    focus: FocusMemory,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = Brush.horizontalGradient(listOf(WhatsKidsColors.HeroStart, WhatsKidsColors.HeroEnd))
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(184.dp)
            .background(background, MaterialTheme.shapes.extraLarge)
            .padding(horizontal = 40.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(36.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_bimo),
            contentDescription = stringResource(R.string.bimo_description),
            modifier = Modifier.height(160.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.home_hero_title),
                style = MaterialTheme.typography.displaySmall,
            )
            Text(
                text = stringResource(R.string.home_hero_body),
                style = MaterialTheme.typography.bodyLarge,
            )
            WkButton(
                text = if (section == CatalogId.LEARNING) {
                    stringResource(R.string.home_hero_start)
                } else {
                    stringResource(section.visuals().titleRes)
                },
                onClick = onStart,
                onFocused = { focus.onFocused(HomeTestTags.START) },
                modifier = Modifier
                    .padding(top = WhatsKidsDimens.SpaceMedium)
                    .testTag(HomeTestTags.START)
                    .focusRequester(focus.requesterFor(HomeTestTags.START)),
            )
        }
    }
}
