package com.whatskids.tv.feature.stories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.core.media.SpeechLine
import com.whatskids.tv.di.AppContainer
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.Story
import com.whatskids.tv.domain.model.StoryPage
import com.whatskids.tv.domain.repository.HabitRepository
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.domain.repository.ProgressRepository
import com.whatskids.tv.domain.repository.StoryRepository
import com.whatskids.tv.feature.choice.ActivityAudio
import com.whatskids.tv.feature.common.stateInViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface StoryUiState {
    data object Loading : StoryUiState
    data object NotFound : StoryUiState
    data class Reading(
        val story: CatalogId,
        val page: StoryPage,
        val index: Int,
        val total: Int,
        val language: LearningLanguage,
    ) : StoryUiState

    /** Panduan kebiasaan diakhiri dengan pertanyaan, bukan langsung dianggap selesai. */
    data class AskHabit(val habit: CatalogId) : StoryUiState

    data class Finished(val story: CatalogId, val nickname: String) : StoryUiState
}

/** Membacakan cerita atau panduan kebiasaan halaman demi halaman. Cerita mengingat halaman terakhir. */
class StoryViewModel(
    private val profileId: Long,
    private val storyKey: String,
    private val profiles: ProfileRepository,
    private val stories: StoryRepository,
    private val progress: ProgressRepository,
    private val habits: HabitRepository,
    private val audio: ActivityAudio,
    private val logger: Logger,
) : ViewModel() {

    private class Session(val profile: ChildProfile, val story: Story) {
        val isHabit: Boolean = story.id.kind == CatalogKind.HABIT
    }

    private var session: Session? = null

    private val _uiState = MutableStateFlow<StoryUiState>(StoryUiState.Loading)
    val uiState: StateFlow<StoryUiState> = _uiState.asStateFlow()

    val isVoiceMissing: StateFlow<Boolean> =
        combine(audio.narrator.missingVoices, uiState) { missing, _ -> session?.profile?.language in missing }
            .stateInViewModel(this, false)

    init {
        viewModelScope.launch { open() }
    }

    fun onNext() {
        val state = _uiState.value as? StoryUiState.Reading ?: return
        when {
            state.index < state.total - 1 -> showPage(state.index + 1)
            session?.isHabit == true -> _uiState.value = StoryUiState.AskHabit(state.story)
            else -> finish()
        }
    }

    fun onPrevious() {
        val state = _uiState.value as? StoryUiState.Reading ?: return
        if (state.index > 0) showPage(state.index - 1)
    }

    fun onRepeat() {
        (_uiState.value as? StoryUiState.Reading)?.let(::read)
    }

    fun onHabitDone() = finish()

    fun onReadAgain() = showPage(0)

    fun onHidden() = audio.narrator.stop()

    override fun onCleared() = audio.narrator.stop()

    private suspend fun open() {
        try {
            val profile = profiles.observeProfile(profileId).first()
            val story = CatalogId.fromKey(storyKey)?.let { stories.getStory(it) }
            if (profile == null || story == null) {
                _uiState.value = StoryUiState.NotFound
                return
            }
            session = Session(profile, story)
            val saved = progress.observeProgress(profileId).first().find { it.topic == story.id }
            showPage((saved?.lastIndex ?: 0).coerceIn(story.pages.indices))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (cause: Exception) {
            logger.error("Gagal membuka cerita $storyKey", cause)
            _uiState.value = StoryUiState.NotFound
        }
    }

    private fun showPage(index: Int) {
        val session = session ?: return
        val pages = session.story.pages
        val state = StoryUiState.Reading(
            story = session.story.id,
            page = pages[index],
            index = index,
            total = pages.size,
            language = session.profile.language,
        )
        _uiState.value = state
        read(state)
        if (!session.isHabit) save { progress.recordSeen(profileId, session.story.id, index) }
    }

    private fun read(state: StoryUiState.Reading) = audio.narrator.speak(
        listOf(
            SpeechLine(
                text = state.page.text[state.language],
                language = state.language,
                clip = "${state.story.key}_${state.index + 1}",
            ),
        ),
    )

    private fun finish() {
        val session = session ?: return
        _uiState.value = StoryUiState.Finished(session.story.id, session.profile.nickname)
        audio.celebrate(session.profile.language)
        save {
            if (session.isHabit) {
                habits.check(profileId, session.story.id)
            } else {
                progress.recordCompleted(profileId, session.story.id)
            }
        }
    }

    private fun save(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (cause: Exception) {
                logger.error("Gagal menyimpan halaman $storyKey", cause)
            }
        }
    }

    companion object {
        fun factory(profileId: Long, storyKey: String, container: AppContainer): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    StoryViewModel(
                        profileId = profileId,
                        storyKey = storyKey,
                        profiles = container.profileRepository,
                        stories = container.storyRepository,
                        progress = container.progressRepository,
                        habits = container.habitRepository,
                        audio = ActivityAudio(container.narrator, container.soundEffects),
                        logger = container.logger,
                    )
                }
            }
    }
}
