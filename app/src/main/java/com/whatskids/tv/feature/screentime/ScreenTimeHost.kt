package com.whatskids.tv.feature.screentime

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import kotlinx.coroutines.delay

private const val NOTICE_MS = 10_000L

/** Membungkus semua layar. [profileId] null berarti layar yang tampil bukan layar anak. */
@Composable
fun ScreenTimeHost(
    profileId: Long?,
    monitor: ScreenTimeMonitor,
    onTimeUp: (Long) -> Unit,
    content: @Composable () -> Unit,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnTimeUp by rememberUpdatedState(onTimeUp)
    var isAlmostUp by remember(profileId) { mutableStateOf(false) }

    LaunchedEffect(profileId, lifecycle) {
        if (profileId == null) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            monitor.watch(profileId, onAlmostUp = { isAlmostUp = true }, onTimeUp = { currentOnTimeUp(profileId) })
        }
    }
    LaunchedEffect(isAlmostUp) {
        if (isAlmostUp) {
            delay(NOTICE_MS)
            isAlmostUp = false
        }
    }

    Box(Modifier.fillMaxSize()) {
        content()
        if (isAlmostUp) AlmostUpNotice(Modifier.align(Alignment.TopCenter))
    }
}

/** Hanya pemberitahuan: tidak mengambil fokus dan hilang sendiri, jadi permainan tidak terganggu. */
@Composable
private fun AlmostUpNotice(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.time_almost_up),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onPrimary,
        modifier = modifier
            .padding(top = WhatsKidsDimens.SafeVertical)
            .background(MaterialTheme.colorScheme.primary, CircleShape)
            .padding(horizontal = 28.dp, vertical = 12.dp),
    )
}
