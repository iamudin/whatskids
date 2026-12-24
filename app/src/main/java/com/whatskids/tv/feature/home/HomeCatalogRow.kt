package com.whatskids.tv.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.FocusMemory
import com.whatskids.tv.core.designsystem.component.WkPictureCard
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.CatalogRow
import com.whatskids.tv.feature.common.visuals

@Composable
internal fun HomeCatalogRow(
    row: CatalogRow,
    nickname: String,
    focus: FocusMemory,
    onOpenItem: (CatalogId) -> Unit,
) {
    val title = when (row.kind) {
        CatalogKind.SECTION -> stringResource(R.string.home_row_sections)
        CatalogKind.TOPIC -> stringResource(R.string.home_row_topics, nickname)
        CatalogKind.HABIT -> stringResource(R.string.home_row_habits)
    }
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = WhatsKidsDimens.SafeHorizontal),
        )
        LazyRow(
            // Kembali ke sebuah baris memilih kartu yang terakhir fokus di baris itu.
            modifier = Modifier.focusRestorer(),
            horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
            // Ruang vertikal supaya kartu yang membesar saat fokus tidak terpotong.
            contentPadding = PaddingValues(
                horizontal = WhatsKidsDimens.SafeHorizontal,
                vertical = 12.dp,
            ),
        ) {
            items(items = row.items, key = { it.id.key }) { item ->
                val tag = HomeTestTags.card(item.id)
                val visuals = item.id.visuals()
                WkPictureCard(
                    label = stringResource(visuals.titleRes),
                    illustration = visuals.illustrationRes,
                    color = visuals.color,
                    onClick = { onOpenItem(item.id) },
                    onFocused = { focus.onFocused(tag) },
                    modifier = Modifier
                        .size(width = 184.dp, height = 164.dp)
                        .testTag(tag)
                        .focusRequester(focus.requesterFor(tag)),
                )
            }
        }
    }
}
