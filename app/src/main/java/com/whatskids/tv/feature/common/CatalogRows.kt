package com.whatskids.tv.feature.common

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.platform.LocalDensity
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
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.domain.model.CatalogRow
import com.whatskids.tv.domain.model.RowKind

/** Daftar vertikal berisi baris kartu horizontal. [header] tampil di atas semua baris. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun CatalogRows(
    rows: List<CatalogRow>,
    nickname: String,
    focus: FocusMemory,
    onOpenItem: (CatalogItem) -> Unit,
    header: LazyListScope.() -> Unit,
) {
    val density = LocalDensity.current
    val columnScroll = remember(density) { CatalogScrollSpec(density) }
    val rowScroll = LocalBringIntoViewSpec.current
    CompositionLocalProvider(LocalBringIntoViewSpec provides columnScroll) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = WhatsKidsDimens.SafeVertical),
            verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
        ) {
            header()
            items(items = rows, key = { it.kind.name }) { row ->
                // Baris horizontal tetap memakai cara menggulir bawaan TV.
                CompositionLocalProvider(LocalBringIntoViewSpec provides rowScroll) {
                    CardRow(row, nickname, focus, onOpenItem)
                }
            }
        }
    }
}

@Composable
private fun CardRow(
    row: CatalogRow,
    nickname: String,
    focus: FocusMemory,
    onOpenItem: (CatalogItem) -> Unit,
) {
    Column {
        Text(
            text = rowTitle(row.kind, nickname),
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
            items(items = row.cards, key = { it.item.id.key }) { card ->
                val tag = catalogCardTag(row.kind, card.item.id)
                val visuals = card.item.id.visuals()
                WkPictureCard(
                    label = card.item.cloud?.title ?: stringResource(visuals.titleRes),
                    illustration = visuals.illustrationRes,
                    color = visuals.color,
                    photo = rememberCardPhoto(card.item.cloud?.thumbnailFile),
                    onClick = { onOpenItem(card.item) },
                    onFocused = { focus.onFocused(tag) },
                    progress = card.progress,
                    stars = card.stars,
                    isDone = card.isDoneToday,
                    modifier = Modifier
                        .size(width = 184.dp, height = 164.dp)
                        .testTag(tag)
                        .focusRequester(focus.requesterFor(tag)),
                )
            }
        }
    }
}

@Composable
private fun rowTitle(kind: RowKind, nickname: String): String = when (kind) {
    RowKind.SECTION -> stringResource(R.string.row_sections)
    RowKind.CONTINUE -> stringResource(R.string.row_continue)
    RowKind.TOPIC -> stringResource(R.string.row_topics, nickname)
    RowKind.MORE_TOPICS -> stringResource(R.string.row_more_topics)
    RowKind.GUESSING_GAME -> stringResource(R.string.row_guessing_games)
    RowKind.MATCHING_GAME -> stringResource(R.string.row_matching_games)
    RowKind.STORY -> stringResource(R.string.row_stories)
    RowKind.CALM_STORY -> stringResource(R.string.row_calm_stories)
    RowKind.COLORING -> stringResource(R.string.row_coloring)
    RowKind.STUDIO -> stringResource(R.string.row_studio)
    RowKind.FAVORITE_VIDEO -> stringResource(R.string.row_favorite_videos)
    RowKind.PICKED_VIDEO -> stringResource(R.string.row_picked_videos)
    RowKind.LEARNING_VIDEO -> stringResource(R.string.row_learning_videos)
    RowKind.CALM_VIDEO -> stringResource(R.string.row_calm_videos)
    RowKind.MOVE -> stringResource(R.string.row_move)
    RowKind.HABIT -> stringResource(R.string.row_habits)
}

/** Kartu yang sama bisa muncul di dua baris, jadi baris Lanjutkan dan Kesukaan memakai awalan sendiri. */
fun catalogCardTag(kind: RowKind, id: CatalogId): String = when (kind) {
    RowKind.CONTINUE -> "continue_${id.key}"
    RowKind.FAVORITE_VIDEO -> "favorite_${id.key}"
    else -> "card_${id.key}"
}
