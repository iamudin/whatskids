package com.whatskids.tv.feature.choice

import com.whatskids.tv.core.media.Narrator
import com.whatskids.tv.core.media.SoundEffect
import com.whatskids.tv.core.media.SoundEffects
import com.whatskids.tv.core.media.SpeechLine
import com.whatskids.tv.domain.model.ChoiceRound
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.LessonPhrases
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Lama pujian tampil sebelum soal berikutnya. */
internal const val PRAISE_DURATION_MS = 1_900L

data class ChoiceUiState(
    val round: ChoiceRound,
    val number: Int,
    val total: Int,
    val language: LearningLanguage,
    val triedIds: Set<String> = emptySet(),
    val feedback: String? = null,
    val isAnswered: Boolean = false,
)

/** Semua suara yang dipakai sebuah aktivitas. */
class ActivityAudio(val narrator: Narrator, private val effects: SoundEffects) {

    /** Memuji anak dan mengembalikan kalimat pujiannya. */
    fun praise(turn: Int, language: LearningLanguage): String {
        val praise = LessonPhrases.praises[turn % LessonPhrases.praises.size][language]
        effects.play(SoundEffect.CORRECT)
        narrator.speak(listOf(SpeechLine(praise, language)))
        return praise
    }

    /** Mengajak mencoba lagi, lalu membacakan [question]. */
    fun inviteRetry(language: LearningLanguage, question: SpeechLine): String {
        val invitation = LessonPhrases.tryAgain[language]
        effects.play(SoundEffect.TRY_AGAIN)
        narrator.speak(listOf(SpeechLine(invitation, language), question))
        return invitation
    }

    fun celebrate(language: LearningLanguage) {
        effects.play(SoundEffect.FINISH)
        narrator.speak(listOf(SpeechLine(LessonPhrases.finished[language], language)))
    }
}

/**
 * Menjalankan soal pilihan bergambar satu per satu untuk kuis dan mini games.
 * Jawaban yang belum tepat hanya memudar, dan soal tetap terbuka sampai anak menemukannya.
 */
class ChoicePlayer(
    private val rounds: List<ChoiceRound>,
    private val language: LearningLanguage,
    private val audio: ActivityAudio,
    private val scope: CoroutineScope,
    private val onState: (ChoiceUiState) -> Unit,
    private val onFinished: () -> Unit,
) {

    private lateinit var state: ChoiceUiState

    fun start() = show(index = 0)

    fun repeat() = audio.narrator.speak(listOf(question(state.round)))

    fun answer(optionId: String) {
        if (state.isAnswered) return
        if (optionId == state.round.answerId) {
            update(state.copy(isAnswered = true, feedback = audio.praise(state.number - 1, language)))
            scope.launch {
                delay(PRAISE_DURATION_MS)
                if (state.number < state.total) show(state.number) else onFinished()
            }
        } else {
            val invitation = audio.inviteRetry(language, question(state.round))
            update(state.copy(triedIds = state.triedIds + optionId, feedback = invitation))
        }
    }

    private fun show(index: Int) {
        update(ChoiceUiState(rounds[index], number = index + 1, total = rounds.size, language = language))
        repeat()
    }

    private fun update(newState: ChoiceUiState) {
        state = newState
        onState(newState)
    }

    private fun question(round: ChoiceRound) = SpeechLine(round.speech[language], language, round.clip)
}
