package com.whatskids.tv.feature.parental

import android.text.format.DateUtils
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.WkProgressBar
import com.whatskids.tv.core.designsystem.theme.WhatsKidsColors
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.CatalogCard
import com.whatskids.tv.domain.model.ChildSettings
import com.whatskids.tv.domain.model.DailyUsage
import com.whatskids.tv.domain.model.RowKind
import com.whatskids.tv.feature.common.catalogCardTag
import com.whatskids.tv.feature.common.visuals
import java.time.LocalDate
import java.time.format.TextStyle

private val ChartHeight = 110.dp

/** Dibulatkan ke atas: 10 detik bermain tidak ditampilkan sebagai 0 menit. */
internal fun Int.toMinutes(): Int = (this + 59) / 60

@Composable
internal fun TimePage(report: ChildReport, viewModel: ParentViewModel) {
    val limit = report.settings.dailyLimitMinutes
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(todayText(report), style = MaterialTheme.typography.titleLarge)
        UsageChart(report.days)
        Text(
            pluralStringResource(R.plurals.parent_habits_week, report.habitsThisWeek, report.habitsThisWeek),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(stringResource(R.string.parent_limit_title), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChildSettings.LIMIT_OPTIONS.forEach { minutes ->
                ChoiceChip(
                    label = minutes?.toString() ?: stringResource(R.string.parent_limit_none),
                    isSelected = minutes == limit,
                    onClick = { viewModel.onDailyLimit(minutes) },
                    modifier = Modifier.testTag(ParentTestTags.limit(minutes)),
                )
            }
        }
        if (limit != null) {
            WkButton(
                text = stringResource(R.string.parent_extra_time, ChildSettings.EXTRA_MINUTES),
                onClick = viewModel::onExtraTime,
                modifier = Modifier.testTag(ParentTestTags.EXTRA_TIME),
            )
        }
    }
}

@Composable
private fun todayText(report: ChildReport): String {
    val today = report.days.last()
    val played = today.seconds.toMinutes()
    val limit = report.settings.dailyLimitMinutes ?: return stringResource(R.string.parent_today, played)
    return stringResource(R.string.parent_today_of, played, limit + today.bonusSeconds / 60)
}

@Composable
private fun UsageChart(days: List<DailyUsage>) {
    val longest = days.maxOf { it.seconds }.coerceAtLeast(1)
    val locale = LocalConfiguration.current.locales[0]
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Bottom) {
        days.forEach { day ->
            val minutes = day.seconds.toMinutes()
            val date = LocalDate.ofEpochDay(day.epochDay)
            val description = stringResource(
                R.string.parent_day_minutes,
                date.dayOfWeek.getDisplayName(TextStyle.FULL, locale),
                minutes,
            )
            Column(
                modifier = Modifier.width(56.dp).semantics(mergeDescendants = true) { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(Modifier.height(ChartHeight), contentAlignment = Alignment.BottomCenter) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(minutes.toString(), style = MaterialTheme.typography.labelMedium)
                        val height = (ChartHeight - 28.dp) * (day.seconds.toFloat() / longest)
                        Box(
                            Modifier
                                .width(40.dp)
                                .height(height.coerceAtLeast(3.dp))
                                .background(WhatsKidsColors.Sky, MaterialTheme.shapes.extraSmall),
                        )
                    }
                }
                Text(
                    text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

/** Setiap baris bisa difokuskan supaya daftar panjang tergulir dengan remote. */
@Composable
internal fun HistoryList(cards: List<CatalogCard>, emptyText: String) {
    if (cards.isEmpty()) {
        Text(emptyText, style = MaterialTheme.typography.bodyLarge)
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    ) {
        items(cards, key = { it.item.id.key }) { HistoryRow(it) }
    }
}

@Composable
private fun HistoryRow(card: CatalogCard) {
    val visuals = card.item.id.visuals()
    WkFocusSurface(
        onClick = {},
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.medium,
        focusedScale = 1.02f,
        modifier = Modifier.fillMaxWidth().testTag("history_" + catalogCardTag(RowKind.SECTION, card.item.id)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(painterResource(visuals.illustrationRes), null, Modifier.size(44.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = card.item.cloud?.title ?: stringResource(visuals.titleRes),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                card.progress?.let { WkProgressBar(progress = it, modifier = Modifier.width(200.dp)) }
            }
            card.lastPlayedAt?.takeIf { it > 0 }?.let { time ->
                val relative = DateUtils.getRelativeTimeSpanString(
                    time,
                    System.currentTimeMillis(),
                    DateUtils.DAY_IN_MILLIS,
                )
                Text(relative.toString(), style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = pluralStringResource(R.plurals.parent_finished_times, card.stars, card.stars),
                style = MaterialTheme.typography.titleSmall,
            )
        }
    }
}
