package com.whatskids.tv.core.media

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.LearningLanguage
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

private const val SPEECH_RATE = 0.85f
private const val SPEECH_PITCH = 1.1f
private const val START_TIMEOUT_MS = 10_000L
private const val LINE_TIMEOUT_MS = 30_000L

/** Pembungkus coroutine untuk mesin text-to-speech bawaan TV. */
internal class TvVoice(context: Context, private val logger: Logger) {

    enum class Result { SPOKEN, MISSING, FAILED }

    private val ready = CompletableDeferred<Boolean>()
    private val pending = ConcurrentHashMap<String, CompletableDeferred<Boolean>>()
    private val nextId = AtomicInteger()

    private val engine = TextToSpeech(context) { status -> ready.complete(status == TextToSpeech.SUCCESS) }

    init {
        engine.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String) = Unit
                override fun onDone(utteranceId: String) = finish(utteranceId, true)
                override fun onStop(utteranceId: String, interrupted: Boolean) = finish(utteranceId, false)
                override fun onError(utteranceId: String, errorCode: Int) = finish(utteranceId, false)

                @Deprecated("Masih wajib diimplementasikan karena abstract di Android")
                override fun onError(utteranceId: String) = finish(utteranceId, false)
            },
        )
    }

    suspend fun speak(text: String, language: LearningLanguage): Result {
        val isReady = withTimeoutOrNull(START_TIMEOUT_MS) { ready.await() } ?: false
        if (!isReady || !selectVoice(language)) return Result.MISSING

        val id = nextId.incrementAndGet().toString()
        val finished = CompletableDeferred<Boolean>().also { pending[id] = it }
        return try {
            val queued = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) == TextToSpeech.SUCCESS
            val spoken = queued && withTimeoutOrNull(LINE_TIMEOUT_MS) { finished.await() } == true
            if (spoken) Result.SPOKEN else Result.FAILED
        } finally {
            // Masih tertunda berarti dibatalkan atau macet, jadi suaranya dihentikan.
            if (pending.remove(id) != null) engine.stop()
        }
    }

    private fun selectVoice(language: LearningLanguage): Boolean {
        val status = engine.setLanguage(Locale.forLanguageTag(language.key))
        if (status < TextToSpeech.LANG_AVAILABLE) {
            logger.debug("Suara ${language.key} tidak tersedia, status=$status")
            return false
        }
        engine.setSpeechRate(SPEECH_RATE)
        engine.setPitch(SPEECH_PITCH)
        return true
    }

    private fun finish(id: String, spoken: Boolean) {
        pending.remove(id)?.complete(spoken)
    }
}
