package com.whatskids.tv.feature.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.core.media.SpeechLine
import com.whatskids.tv.di.AppContainer
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.Lesson
import com.whatskids.tv.domain.model.LessonItem
import com.whatskids.tv.domain.model.QuizBuilder
import com.whatskids.tv.domain.repository.LessonRepository
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.domain.repository.ProgressRepository
import com.whatskids.tv.feature.choice.ActivityAudio
import com.whatskids.tv.feature.choice.ChoicePlayer
import com.whatskids.tv.feature.common.stateInViewModel
import kotlinx.coroutines.CancellationException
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
    private val audio: ActivityAudio,
    private val quizBuilder: QuizBuilder,
    private val logger: Logger,
) : ViewModel() {

    private class Session(val profile: ChildProfile, val lesson: Lesson) {
        /** Pelajaran dua bahasa bertanya dalam bahasa yang sedang dikenalkan. */
        val secondLanguage: LearningLanguage? =
            if (lesson.isBilingual) LearningLanguage.entries.first { it != profile.language } else null
        val quizLanguage: LearningLanguage = secondLanguage ?: profile.language
    }

    private var session: Session? = null
    private var quiz: ChoicePlayer? = null

    private val _uiState = MutableStateFlow<LessonUiState>(LessonUiState.Loading)
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()

    /** True bila bahasa yang sedang dipakai tidak punya suara di TV ini. */
    val isVoiceMissing: StateFlow<Boolean> =
        combine(audio.narrator.missingVoices, uiState) { missing, state -> state.languages().any { it in missing } }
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
            is LessonUiState.Quiz -> quiz?.repeat()
            else -> Unit
        }
    }

    fun onAnswer(optionId: String) {
        quiz?.answer(optionId)
    }

    fun onPlayAgain() = showCard(0)

    /** Dipanggil saat layar tidak terlihat lagi, misalnya ketika tombol Home ditekan. */
    fun onHidden() = audio.narrator.stop()

    override fun onCleared() = audio.narrator.stop()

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
        quiz = ChoicePlayer(
            rounds = quizBuilder.build(session.lesson, session.profile.ageGroup),
            language = session.quizLanguage,
            audio = audio,
            scope = viewModelScope,
            onState = { _uiState.value = LessonUiState.Quiz(it) },
            onFinished = { finish(session) },
        ).also { it.start() }
    }

    private fun finish(session: Session) {
        _uiState.value = LessonUiState.Finished(session.lesson.topic, session.profile.nickname)
        audio.celebrate(session.quizLanguage)
        saveProgress { recordCompleted(profileId, session.lesson.topic) }
    }

    private fun readCard(session: Session, item: LessonItem) = audio.narrator.speak(
        listOfNotNull(session.profile.language, session.secondLanguage).map { language ->
            SpeechLine(item.speech[language], language, clip = "${session.lesson.topic.key}_${item.id}")
        },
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
        is LessonUiState.Quiz -> listOf(choice.language)
        else -> emptyList()
    }

    companion object {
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
                        audio = ActivityAudio(container.narrator, container.soundEffects),
                        quizBuilder = QuizBuilder(),
                        logger = container.logger,
                    )
                }
            }
    }
}
