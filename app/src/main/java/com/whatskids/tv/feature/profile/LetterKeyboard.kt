package com.whatskids.tv.feature.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester

private const val KEYS_PER_ROW = 7
private val KeySize = 64.dp

private sealed interface KeyboardKey {
    data class Letter(val char: Char) : KeyboardKey
    data object Space : KeyboardKey
    data object Delete : KeyboardKey
}

private val KeyRows: List<List<KeyboardKey>> =
    (('A'..'Z').map { KeyboardKey.Letter(it) } + KeyboardKey.Space + KeyboardKey.Delete).chunked(KEYS_PER_ROW)

/**
 * Keyboard huruf milik aplikasi: 26 huruf, spasi, dan hapus dalam 4 baris. Dipakai sebagai
 * pengganti keyboard sistem, yang tampilan dan cara keluarnya berbeda pada setiap merek TV.
 */
@Composable
internal fun LetterKeyboard(
    onLetter: (Char) -> Unit,
    onSpace: () -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        KeyRows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { key ->
                    when (key) {
                        is KeyboardKey.Letter -> LetterKey(key.char, onClick = { onLetter(key.char) })
                        KeyboardKey.Space -> IconKey(
                            label = stringResource(R.string.key_space),
                            tag = AddProfileTestTags.KEY_SPACE,
                            onClick = onSpace,
                        ) { SpaceIcon() }
                        KeyboardKey.Delete -> IconKey(
                            label = stringResource(R.string.key_delete),
                            tag = AddProfileTestTags.KEY_DELETE,
                            onClick = onBackspace,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_backspace),
                                contentDescription = null,
                                modifier = Modifier.size(36.dp).align(Alignment.Center),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LetterKey(letter: Char, onClick: () -> Unit) {
    WkFocusSurface(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .size(KeySize)
            .testTag(AddProfileTestTags.key(letter))
            .focusRequester(rememberInitialFocusRequester(requestFocus = letter == 'A')),
    ) {
        Text(
            text = letter.toString(),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun IconKey(
    label: String,
    tag: String,
    onClick: () -> Unit,
    icon: @Composable BoxScope.() -> Unit,
) {
    WkFocusSurface(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .size(KeySize)
            .testTag(tag)
            .semantics { contentDescription = label },
        content = icon,
    )
}

@Composable
private fun BoxScope.SpaceIcon() {
    val color = MaterialTheme.colorScheme.onSecondary
    Canvas(Modifier.size(width = 30.dp, height = 12.dp).align(Alignment.Center)) {
        val stroke = 4.dp.toPx()
        val corners = listOf(
            Offset(0f, 0f),
            Offset(0f, size.height),
            Offset(size.width, size.height),
            Offset(size.width, 0f),
        )
        corners.zipWithNext().forEach { (from, to) -> drawLine(color, from, to, stroke, StrokeCap.Round) }
    }
}
