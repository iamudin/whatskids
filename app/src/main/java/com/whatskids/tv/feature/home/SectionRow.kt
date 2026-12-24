package com.whatskids.tv.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.AppSection
import com.whatskids.tv.domain.model.SectionId
import com.whatskids.tv.feature.section.visuals

/**
 * Baris kartu menu utama. Kartu terakhir yang fokus diingat, sehingga setelah menekan Back
 * dari sebuah bagian, anak kembali ke kartu yang sama, bukan ke awal baris.
 */
@Composable
internal fun SectionRow(
    sections: List<AppSection>,
    onOpenSection: (SectionId) -> Unit,
    modifier: Modifier = Modifier,
) {
    var lastFocusedKey by rememberSaveable { mutableStateOf(sections.first().id.key) }
    val initialKey = remember { lastFocusedKey }
    var initialFocusDone by remember { mutableStateOf(false) }

    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
        // Ruang vertikal supaya kartu yang membesar saat fokus tidak terpotong.
        contentPadding = PaddingValues(
            horizontal = WhatsKidsDimens.SafeHorizontal,
            vertical = WhatsKidsDimens.SpaceMedium,
        ),
    ) {
        items(items = sections, key = { it.id.key }) { section ->
            val key = section.id.key
            SectionCard(
                section = section,
                onClick = { onOpenSection(section.id) },
                onFocused = { lastFocusedKey = key },
                modifier = Modifier.focusRequester(
                    rememberInitialFocusRequester(
                        requestFocus = !initialFocusDone && key == initialKey,
                        onRequested = { initialFocusDone = true },
                    ),
                ),
            )
        }
    }
}

@Composable
private fun SectionCard(
    section: AppSection,
    onClick: () -> Unit,
    onFocused: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visuals = section.id.visuals
    WkFocusSurface(
        onClick = onClick,
        containerColor = visuals.color,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.large,
        onFocused = onFocused,
        modifier = modifier
            .size(width = 184.dp, height = 168.dp)
            .testTag(HomeTestTags.sectionCard(section.id)),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                space = WhatsKidsDimens.SpaceSmall,
                alignment = Alignment.CenterVertically,
            ),
        ) {
            Image(
                painter = painterResource(visuals.illustrationRes),
                contentDescription = null,
                modifier = Modifier.size(92.dp),
            )
            Text(
                text = stringResource(visuals.titleRes),
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}

object HomeTestTags {
    fun sectionCard(id: SectionId): String = "section_card_${id.key}"
}
