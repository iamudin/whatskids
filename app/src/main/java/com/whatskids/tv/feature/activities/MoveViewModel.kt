package com.whatskids.tv.feature.activities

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
import com.whatskids.tv.domain.model.MoveRoutine
import com.whatskids.tv.domain.model.MoveStep
import com.whatskids.tv.domain.repository.MoveRepository
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.domain.repository.ProgressRepository
import com.whatskids.tv.feature.choice.ActivityAudio
import com.whatskids.tv.feature.common.stateInViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val SECOND_MS = 1_000L

sealed interface MoveUiState {
    data object Loading : MoveUiState
    data object NotFound : MoveUiState
    data class Moving(
        val routine: CatalogId,
        val step: MoveStep,
        val index: Int,
        val total: Int,
        val secondsLeft: Int,
        val language: LearningLanguage,
        val isPaused: Boolean = false,
    ) : MoveUiState

    data class Finished(val routine: CatalogId, val nickname: String) : MoveUiState
}

/** Memandu gerakan satu per satu. Gerakan berganti sendiri, dan anak boleh berhenti kapan saja. */
class MoveViewModel(
    private val profileId: Long,
    private val routineKey: String,
    private val profiles: ProfileRepository,
    private val routines: MoveRepository,
    private val progress: ProgressRepository,
    private val audio: ActivityAudio,
    private val logger: Logger,
) : ViewModel() {

    private class Session(val profile: ChildProfile, val routine: MoveRoutine)

    private var session: Session? = null
    private var countdown: Job? = null

    private val _uiState = MutableStateFlow<MoveUiState>(MoveUiState.Loading)
    val uiState: StateFlow<MoveUiState> = _uiState.asStateFlow()

    val isVoiceMissing: StateFlow<Boolean> =
        combine(audio.narrator.missingVoices, uiState) { missing, _ -> session?.profile?.language in missing }
            .stateInViewModel(this, false)

    init {
        viewModelScope.launch { open() }
    }

    fun onTogglePause() {
        val state = moving() ?: return
        if (state.isPaused) resume(state) else pause(state)
    }

    fun onNext() {
        val state = moving() ?: return
        if (state.index < state.total - 1) showStep(state.index + 1) else finish()
    }

    fun onPrevious() {
        val state = moving() ?: return
        if (state.index > 0) showStep(state.index - 1)
    }

    fun onMoveAgain() = showStep(0)

    fun onHidden() {
        audio.narrator.stop()
        moving()?.let(::pause)
    }

    override fun onCleared() = audio.narrator.stop()

    private suspend fun open() {
        try {
            val profile = profiles.observeProfile(profileId).first()
            val routine = CatalogId.fromKey(routineKey)?.let { routines.getRoutine(it) }
            if (profile == null || routine == null) {
                _uiState.value = MoveUiState.NotFound
                return
            }
            session = Session(profile, routine)
            showStep(0)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (cause: Exception) {
            logger.error("Gagal membuka gerakan $routineKey", cause)
            _uiState.value = MoveUiState.NotFound
        }
    }

    private fun showStep(index: Int) {
        val session = session ?: return
        val step = session.routine.steps[index]
        val language = session.profile.language
        val state = MoveUiState.Moving(
            routine = session.routine.id,
            step = step,
            index = index,
            total = session.routine.steps.size,
            secondsLeft = step.seconds,
            language = language,
        )
        audio.narrator.speak(
            listOf(SpeechLine(step.text[language], language, clip = "${session.routine.id.key}_${index + 1}")),
        )
        resume(state)
    }

    private fun pause(state: MoveUiState.Moving) {
        countdown?.cancel()
        _uiState.value = state.copy(isPaused = true)
    }

    private fun resume(state: MoveUiState.Moving) {
        countdown?.cancel()
        _uiState.value = state.copy(isPaused = false)
        countdown = viewModelScope.launch {
            for (left in state.secondsLeft - 1 downTo 0) {
                delay(SECOND_MS)
                _uiState.value = state.copy(isPaused = false, secondsLeft = left)
            }
            onNext()
        }
    }

    private fun finish() {
        val session = session ?: return
        countdown?.cancel()
        _uiState.value = MoveUiState.Finished(session.routine.id, session.profile.nickname)
        audio.celebrate(session.profile.language)
        viewModelScope.launch {
            try {
                progress.recordCompleted(profileId, session.routine.id)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (cause: Exception) {
                logger.error("Gagal menyimpan gerakan $routineKey", cause)
            }
        }
    }

    private fun moving() = _uiState.value as? MoveUiState.Moving

    companion object {
        fun factory(profileId: Long, routineKey: String, container: AppContainer): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    MoveViewModel(
                        profileId = profileId,
                        routineKey = routineKey,
                        profiles = container.profileRepository,
                        routines = container.moveRepository,
                        progress = container.progressRepository,
                        audio = ActivityAudio(container.narrator, container.soundEffects),
                        logger = container.logger,
                    )
                }
            }
    }
}
