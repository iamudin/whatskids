package com.whatskids.tv.feature.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.core.media.Narrator
import com.whatskids.tv.core.media.SoundEffect
import com.whatskids.tv.core.media.SoundEffects
import com.whatskids.tv.core.media.SpeechLine
import com.whatskids.tv.di.AppContainer
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.Lesson
import com.whatskids.tv.domain.model.LessonItem
import com.whatskids.tv.domain.model.LessonPhrases
import com.whatskids.tv.domain.model.QuizBuilder
import com.whatskids.tv.domain.model.QuizQuestion
import com.whatskids.tv.domain.repository.LessonRepository
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.domain.repository.ProgressRepository
import com.whatskids.tv.feature.common.stateInViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Tempat data pelajaran dibaca dan disimpan. */
class LessonSources(
    val profiles: ProfileRepository,
    val lessons: LessonRepository,
    val progress: ProgressRepository,
)

/**
 * Satu pelajaran: jelajahi semua kartu, jawab kuis pendek, lalu selesai.
 * Jawaban yang belum tepat tidak pernah mengurangi apa pun; anak hanya diajak mencoba lagi.
 */
class LessonViewModel(
    private val profileId: Long,
    private val topicKey: String,
    private val sources: LessonSources,
    private val narrator: Narrator,
    private val effects: SoundEffects,
    private val quizBuilder: QuizBuilder,
    private val logger: Logger,
) : ViewModel() {

    private class Session(val profile: ChildProfile, val lesson: Lesson) {
        var questions: List<QuizQuestion> = emptyList()

        /** Pelajaran dua bahasa bertanya dalam bahasa yang sedang dikenalkan. */
        val secondLanguage: LearningLanguage? =
            if (lesson.isBilingual) LearningLanguage.entries.first { it != profile.language } else null
        val quizLanguage: LearningLanguage = secondLanguage ?: profile.language
    }

    private var session: Session? = null

    private val _uiState = MutableStateFlow<LessonUiState>(LessonUiState.Loading)
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()

    /** True bila bahasa yang sedang dipakai tidak punya suara di TV ini. */
    val isVoiceMissing: StateFlow<Boolean> =
        combine(narrator.missingVoices, uiState) { missing, state -> state.languages().any { it in missing } }
            .stateInViewModel(this, false)

    init {
        viewModelScope.launch { open() }
    }

    fun onNext() {
        val state = _uiState.value as? LessonUiState.Exploring ?: return
        if (state.index < state.total - 1) showCard(state.index + 1) else startQuiz()
    }

    fun onPrevious() {
        val state = _uiState.value as? LessonUiState.Exploring ?: return
        if (state.index > 0) showCard(state.index - 1)
    }

    fun onRepeat() {
        val session = session ?: return
        when (val state = _uiState.value) {
            is LessonUiState.Exploring -> {
                _uiState.value = state.copy(repeatCount = state.repeatCount + 1)
                readCard(session, state.item)
            }
            is LessonUiState.Quiz -> readQuestion(session, state.question)
            else -> Unit
        }
    }

    fun onAnswer(itemId: String) {
        val session = session ?: return
        val state = _uiState.value as? LessonUiState.Quiz ?: return
        if (state.isAnswered) return
        if (itemId == state.question.target.id) acceptAnswer(session, state) else inviteRetry(session, state, itemId)
    }

    fun onPlayAgain() = showCard(0)

    /** Dipanggil saat layar tidak terlihat lagi, misalnya ketika tombol Home ditekan. */
    fun onHidden() = narrator.stop()

    override fun onCleared() = narrator.stop()

    private suspend fun open() {
        try {
            val topic = CatalogId.fromKey(topicKey)
            val lesson = topic?.let { sources.lessons.getLesson(it) }
            val profile = sources.profiles.observeProfile(profileId).first()
            if (lesson == null || lesson.items.isEmpty() || profile == null) {
                _uiState.value = LessonUiState.NotFound
                return
            }
            session = Session(profile, lesson)
            val saved = sources.progress.observeProgress(profileId).first().find { it.topic == topic }
            showCard((saved?.lastIndex ?: 0).coerceIn(lesson.items.indices))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (cause: Exception) {
            logger.error("Gagal membuka pelajaran $topicKey", cause)
            _uiState.value = LessonUiState.NotFound
        }
    }

    private fun showCard(index: Int) {
        val session = session ?: return
        val item = session.lesson.items[index]
        _uiState.value = LessonUiState.Exploring(
            topic = session.lesson.topic,
            item = item,
            index = index,
            total = session.lesson.items.size,
            language = session.profile.language,
            secondLanguage = session.secondLanguage,
        )
        readCard(session, item)
        saveProgress { recordSeen(profileId, session.lesson.topic, index) }
    }

    private fun startQuiz() {
        val session = session ?: return
        session.questions = quizBuilder.build(session.lesson, session.profile.ageGroup)
        showQuestion(session, index = 0)
    }

    private fun showQuestion(session: Session, index: Int) {
        val question = session.questions[index]
        _uiState.value = LessonUiState.Quiz(question, index + 1, session.questions.size, session.quizLanguage)
        readQuestion(session, question)
    }

    private fun acceptAnswer(session: Session, state: LessonUiState.Quiz) {
        val praise = LessonPhrases.praises[(state.number - 1) % LessonPhrases.praises.size][state.language]
        _uiState.value = state.copy(isAnswered = true, feedback = praise)
        effects.play(SoundEffect.CORRECT)
        narrator.speak(listOf(SpeechLine(praise, state.language)))
        viewModelScope.launch {
            delay(PRAISE_DURATION_MS)
            if (state.number < state.total) showQuestion(session, state.number) else finish(session)
        }
    }

    private fun inviteRetry(session: Session, state: LessonUiState.Quiz, itemId: String) {
        val invitation = LessonPhrases.tryAgain[state.language]
        _uiState.value = state.copy(triedIds = state.triedIds + itemId, feedback = invitation)
        effects.play(SoundEffect.TRY_AGAIN)
        narrator.speak(
            listOf(SpeechLine(invitation, state.language), questionLine(session, state.question)),
        )
    }

    private fun finish(session: Session) {
        _uiState.value = LessonUiState.Finished(session.lesson.topic, session.profile.nickname)
        effects.play(SoundEffect.FINISH)
        narrator.speak(listOf(SpeechLine(LessonPhrases.finished[session.quizLanguage], session.quizLanguage)))
        saveProgress { recordCompleted(profileId, session.lesson.topic) }
    }

    private fun readCard(session: Session, item: LessonItem) = narrator.speak(
        listOfNotNull(session.profile.language, session.secondLanguage).map { language ->
            SpeechLine(item.speech[language], language, clip = "${session.lesson.topic.key}_${item.id}")
        },
    )

    private fun readQuestion(session: Session, question: QuizQuestion) =
        narrator.speak(listOf(questionLine(session, question)))

    private fun questionLine(session: Session, question: QuizQuestion) = SpeechLine(
        text = question.target.prompt[session.quizLanguage],
        language = session.quizLanguage,
        clip = "${session.lesson.topic.key}_${question.target.id}_tanya",
    )

    /** Gagal menyimpan progress tidak boleh menghentikan anak belajar. */
    private fun saveProgress(save: suspend ProgressRepository.() -> Unit) {
        viewModelScope.launch {
            try {
                sources.progress.save()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (cause: Exception) {
                logger.error("Gagal menyimpan progress $topicKey", cause)
            }
        }
    }

    private fun LessonUiState.languages(): List<LearningLanguage> = when (this) {
        is LessonUiState.Exploring -> listOfNotNull(language, secondLanguage)
        is LessonUiState.Quiz -> listOf(language)
        else -> emptyList()
    }

    companion object {
        const val PRAISE_DURATION_MS = 1_900L

        fun factory(profileId: Long, topicKey: String, container: AppContainer): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    LessonViewModel(
                        profileId = profileId,
                        topicKey = topicKey,
                        sources = LessonSources(
                            container.profileRepository,
                            container.lessonRepository,
                            container.progressRepository,
                        ),
                        narrator = container.narrator,
                        effects = container.soundEffects,
                        quizBuilder = QuizBuilder(),
                        logger = container.logger,
                    )
                }
            }
    }
}
