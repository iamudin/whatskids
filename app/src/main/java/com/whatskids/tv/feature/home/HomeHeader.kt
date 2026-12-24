package com.whatskids.tv.feature.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.FocusMemory
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.feature.common.visuals

@Composable
internal fun HomeHeader(
    profile: ChildProfile,
    focus: FocusMemory,
    actions: HomeActions,
    modifier: Modifier = Modifier,
) {
    val avatar = profile.avatar.visuals()
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.weight(1f))
        Text(
            text = stringResource(R.string.home_hello, profile.nickname),
            style = MaterialTheme.typography.titleMedium,
        )
        HeaderButton(
            tag = HomeTestTags.PROFILE,
            label = stringResource(R.string.home_switch_profile),
            icon = avatar.illustrationRes,
            iconSize = 44.dp,
            color = avatar.color,
            focus = focus,
            onClick = actions.onSwitchProfile,
        )
        // Sengaja kecil dan tanpa warna, supaya tidak menarik perhatian anak.
        HeaderButton(
            tag = HomeTestTags.PARENT,
            label = stringResource(R.string.home_parent_mode),
            icon = R.drawable.ic_parent,
            iconSize = 26.dp,
            color = MaterialTheme.colorScheme.background,
            focus = focus,
            onClick = actions.onOpenParentMode,
        )
    }
}

@Composable
private fun HeaderButton(
    tag: String,
    label: String,
    @DrawableRes icon: Int,
    iconSize: Dp,
    color: Color,
    focus: FocusMemory,
    onClick: () -> Unit,
) {
    WkFocusSurface(
        onClick = onClick,
        containerColor = color,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = CircleShape,
        onFocused = { focus.onFocused(tag) },
        modifier = Modifier
            .size(56.dp)
            .testTag(tag)
            .semantics { contentDescription = label }
            .focusRequester(focus.requesterFor(tag)),
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(iconSize).align(Alignment.Center),
        )
    }
}
