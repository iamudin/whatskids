package com.whatskids.tv.core.media

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch

enum class SoundEffect(val assetPath: String) {
    CORRECT("audio/fx/correct.m4a"),

    /** Dua nada lembut, bukan bunyi "salah". */
    TRY_AGAIN("audio/fx/try_again.m4a"),
    FINISH("audio/fx/finish.m4a"),
}

interface SoundEffects {
    fun play(effect: SoundEffect)
}

class ClipSoundEffects(
    private val player: ClipPlayer,
    private val scope: CoroutineScope,
) : SoundEffects {

    private var current: Job? = null

    override fun play(effect: SoundEffect) {
        val previous = current
        current = scope.launch {
            previous?.cancelAndJoin()
            player.play(effect.assetPath)
        }
    }
}
