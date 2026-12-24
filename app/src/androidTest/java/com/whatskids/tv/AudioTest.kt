package com.whatskids.tv

import android.util.Log
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.whatskids.tv.core.common.AndroidLogger
import com.whatskids.tv.core.media.ClipPlayer
import com.whatskids.tv.core.media.SoundEffect
import com.whatskids.tv.core.media.TvVoice
import com.whatskids.tv.domain.model.LearningLanguage
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

private const val TIMEOUT_MS = 20_000L

@RunWith(AndroidJUnit4::class)
class AudioTest {

    private val application = ApplicationProvider.getApplicationContext<WhatsKidsApplication>()
    private val logger = AndroidLogger(isDebug = true)

    @Test
    fun everySoundEffectPlaysToTheEnd() = runBlocking {
        val player = ClipPlayer(application, logger)
        SoundEffect.entries.forEach { effect ->
            assertTrue("$effect gagal diputar", withTimeout(TIMEOUT_MS) { player.play(effect.assetPath) })
        }
    }

    @Test
    fun missingClipFailsWithoutCrashing() = runBlocking {
        val player = ClipPlayer(application, logger)
        assertFalse(withTimeout(TIMEOUT_MS) { player.play("audio/id/tidak-ada.mp3") })
    }

    /** Setiap TV punya suara yang berbeda. Yang wajib: selalu ada jawaban dan tidak pernah crash. */
    @Test
    fun voiceAlwaysReportsAResult() = runBlocking {
        val voice = TvVoice(application, logger)
        LearningLanguage.entries.forEach { language ->
            val result = withTimeout(2 * TIMEOUT_MS) { voice.speak("Halo", language) }
            Log.i("WKSUARA", "${language.key}=$result")
        }
    }
}
