package com.whatskids.tv.feature.parental

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester

private val KeyWidth = 42.dp
private val KeyHeight = 50.dp
private val KeySpace = 7.dp

private enum class KeyLayer(val rows: List<String>) {
    LOWER(listOf("1234567890", "qwertyuiop", "asdfghjkl@", "zxcvbnm.-_")),
    UPPER(listOf("1234567890", "QWERTYUIOP", "ASDFGHJKL@", "ZXCVBNM.-_")),
    SYMBOLS(listOf("!\"#$%&'()*", "+,-./:;<=>", "?@[\\]^_`{|", "}~")),
}

/** Keyboard lengkap untuk email dan kata sandi. Hanya dipakai di layar yang sudah dilindungi PIN. */
@Composable
internal fun TextKeyboard(onType: (Char) -> Unit, onBackspace: () -> Unit, modifier: Modifier = Modifier) {
    var layer by remember { mutableStateOf(KeyLayer.LOWER) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(KeySpace)) {
        layer.rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(KeySpace)) {
                row.forEach { char ->
                    TextKey(
                        label = char.toString(),
                        tag = KeyboardTestTags.key(char),
                        onClick = { onType(char) },
                        isInitial = char == 'q',
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(KeySpace)) {
            val wide = KeyWidth * 2 + KeySpace
            val isUpper = layer == KeyLayer.UPPER
            ControlKey(
                label = if (isUpper) "abc" else "ABC",
                description = stringResource(if (isUpper) R.string.key_lowercase else R.string.key_uppercase),
                tag = KeyboardTestTags.CASE,
                width = wide,
                onClick = { layer = if (isUpper) KeyLayer.LOWER else KeyLayer.UPPER },
            )
            ControlKey(
                label = "#+=",
                description = stringResource(R.string.key_symbols),
                tag = KeyboardTestTags.SYMBOLS,
                width = wide,
                onClick = { layer = if (layer == KeyLayer.SYMBOLS) KeyLayer.LOWER else KeyLayer.SYMBOLS },
            )
            val delete = stringResource(R.string.key_delete)
            ControlKey(delete, delete, KeyboardTestTags.DELETE, KeyWidth * 3 + KeySpace * 2, onBackspace)
        }
    }
}

@Composable
private fun ControlKey(label: String, description: String, tag: String, width: Dp, onClick: () -> Unit) = TextKey(
    label = label,
    tag = tag,
    onClick = onClick,
    width = width,
    color = MaterialTheme.colorScheme.secondary,
    description = description,
)

@Composable
private fun TextKey(
    label: String,
    tag: String,
    onClick: () -> Unit,
    width: Dp = KeyWidth,
    color: Color = MaterialTheme.colorScheme.surface,
    description: String = label,
    isInitial: Boolean = false,
) {
    WkFocusSurface(
        onClick = onClick,
        containerColor = color,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
            .width(width)
            .height(KeyHeight)
            .testTag(tag)
            .semantics { contentDescription = description }
            .focusRequester(rememberInitialFocusRequester(requestFocus = isInitial)),
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Center))
    }
}

object KeyboardTestTags {
    const val CASE = "text_case"
    const val SYMBOLS = "text_symbols"
    const val DELETE = "text_delete"

    fun key(char: Char): String = "text_$char"
}
