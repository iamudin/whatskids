package com.whatskids.tv.core.media

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.whatskids.tv.core.common.Logger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Memutar satu klip audio pendek dari folder assets sampai selesai. */
class ClipPlayer(context: Context, private val logger: Logger) {

    private val player: ExoPlayer by lazy { ExoPlayer.Builder(context).build() }

    /** Mengembalikan true bila klip terputar sampai habis. Pembatalan coroutine menghentikan suara. */
    suspend fun play(assetPath: String): Boolean = withContext(Dispatchers.Main.immediate) {
        val finished = CompletableDeferred<Boolean>()
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) finished.complete(true)
            }

            override fun onPlayerError(error: PlaybackException) {
                logger.error("Klip $assetPath gagal diputar", error)
                finished.complete(false)
            }
        }
        player.addListener(listener)
        try {
            player.setMediaItem(MediaItem.fromUri("asset:///$assetPath"))
            player.prepare()
            player.play()
            finished.await()
        } finally {
            player.removeListener(listener)
            player.stop()
        }
    }
}
