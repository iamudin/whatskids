package com.whatskids.tv.core.media

import android.content.Context
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.LearningLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Memakai rekaman bila ada di assets/audio/{id|en}/, dan suara bawaan TV bila tidak ada.
 * Rekaman bisa ditambahkan sebagian demi sebagian tanpa mengubah kode.
 */
class TvNarrator(
    private val context: Context,
    private val clips: ClipPlayer,
    private val scope: CoroutineScope,
    private val logger: Logger,
) : Narrator {

    private val voice by lazy { TvVoice(context, logger) }
    private val recordings by lazy { LearningLanguage.entries.associateWith(::findRecordings) }
    private var current: Job? = null

    private val _missingVoices = MutableStateFlow<Set<LearningLanguage>>(emptySet())
    override val missingVoices: StateFlow<Set<LearningLanguage>> = _missingVoices.asStateFlow()

    override fun speak(lines: List<SpeechLine>) {
        val previous = current
        current = scope.launch {
            // Ditunggu sampai benar-benar berhenti, supaya tidak ikut mematikan bacaan yang baru.
            previous?.cancelAndJoin()
            lines.forEach { say(it) }
        }
    }

    override fun stop() {
        current?.cancel()
    }

    private suspend fun say(line: SpeechLine) {
        val recording = line.clip?.let { recordings.getValue(line.language)[it] }
        if (recording != null && clips.play(recording)) return
        when (voice.speak(line.text, line.language)) {
            TvVoice.Result.MISSING -> _missingVoices.update { it + line.language }
            TvVoice.Result.SPOKEN -> _missingVoices.update { it - line.language }
            TvVoice.Result.FAILED -> logger.debug("Kalimat tidak terucap: ${line.text}")
        }
    }

    /** Nama klip tanpa ekstensi ke alamat filenya. */
    private fun findRecordings(language: LearningLanguage): Map<String, String> {
        val folder = "audio/${language.key}"
        return context.assets.list(folder).orEmpty().associate { it.substringBeforeLast('.') to "$folder/$it" }
    }
}
