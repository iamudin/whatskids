package com.whatskids.tv.feature.games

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
import com.whatskids.tv.domain.model.LocalizedText
import com.whatskids.tv.domain.model.PuzzleBoard
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.domain.repository.ProgressRepository
import com.whatskids.tv.domain.usecase.GameBuilder
import com.whatskids.tv.feature.choice.ActivityAudio
import com.whatskids.tv.feature.choice.ChoicePlayer
import com.whatskids.tv.feature.choice.ChoiceUiState
import com.whatskids.tv.feature.choice.PRAISE_DURATION_MS
import com.whatskids.tv.feature.common.stateInViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val puzzleQuestion = LocalizedText("Potongan mana yang pas?", "Which piece fits?")

/** Potongan dipasang berurutan, jadi [nextSlot] selalu petak kosong pertama. */
data class PuzzleUiState(
    val board: PuzzleBoard,
    val language: LearningLanguage,
    val nextSlot: Int = 0,
    val triedPieces: Set<Int> = emptySet(),
    val feedback: String? = null,
) {
    val remaining: List<Int> get() = board.tray.filter { it >= nextSlot }
    val isComplete: Boolean get() = nextSlot == board.pieceCount
}

sealed interface GameUiState {
    data object Loading : GameUiState
    data object NotFound : GameUiState
    data class Choosing(val game: CatalogId, val choice: ChoiceUiState) : GameUiState
    data class Puzzling(val puzzle: PuzzleUiState) : GameUiState
    data class Finished(val game: CatalogId, val nickname: String) : GameUiState
}

/** Menjalankan semua mini games. Tidak ada batas waktu, nyawa, atau nilai yang berkurang. */
class GameViewModel(
    private val profileId: Long,
    private val gameKey: String,
    private val profiles: ProfileRepository,
    private val progress: ProgressRepository,
    private val loadBuilder: suspend () -> GameBuilder,
    private val audio: ActivityAudio,
    private val logger: Logger,
) : ViewModel() {

    private class Session(val profile: ChildProfile, val game: CatalogId, val builder: GameBuilder)

    private var session: Session? = null
    private var choices: ChoicePlayer? = null

    private val _uiState = MutableStateFlow<GameUiState>(GameUiState.Loading)
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    val isVoiceMissing: StateFlow<Boolean> =
        combine(audio.narrator.missingVoices, uiState) { missing, _ -> session?.profile?.language in missing }
            .stateInViewModel(this, false)

    init {
        viewModelScope.launch { open() }
    }

    fun onAnswer(optionId: String) {
        choices?.answer(optionId)
    }

    fun onPiece(piece: Int) {
        val state = (_uiState.value as? GameUiState.Puzzling)?.puzzle ?: return
        if (state.isComplete || piece < state.nextSlot) return
        if (piece == state.nextSlot) placePiece(state) else retryPiece(state, piece)
    }

    fun onRepeat() {
        when (val state = _uiState.value) {
            is GameUiState.Choosing -> choices?.repeat()
            is GameUiState.Puzzling -> audio.narrator.speak(listOf(puzzleLine(state.puzzle.language)))
            else -> Unit
        }
    }

    /** Setiap kali main lagi, soalnya diacak ulang. */
    fun onPlayAgain() {
        val session = session ?: return
        if (session.game == CatalogId.PUZZLE) startPuzzle(session) else startChoices(session)
    }

    fun onHidden() = audio.narrator.stop()

    override fun onCleared() = audio.narrator.stop()

    private suspend fun open() {
        try {
            val profile = profiles.observeProfile(profileId).first()
            val game = CatalogId.fromKey(gameKey)
            if (profile == null || game == null) {
                _uiState.value = GameUiState.NotFound
                return
            }
            session = Session(profile, game, loadBuilder())
            onPlayAgain()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (cause: Exception) {
            logger.error("Gagal membuka permainan $gameKey", cause)
            _uiState.value = GameUiState.NotFound
        }
    }

    private fun startChoices(session: Session) {
        val rounds = session.builder.choiceRounds(session.game, session.profile.ageGroup)
        if (rounds.isEmpty()) {
            _uiState.value = GameUiState.NotFound
            return
        }
        choices = ChoicePlayer(
            rounds = rounds,
            language = session.profile.language,
            audio = audio,
            scope = viewModelScope,
            onState = { _uiState.value = GameUiState.Choosing(session.game, it) },
            onFinished = { finish(session) },
        ).also { it.start() }
    }

    private fun startPuzzle(session: Session) {
        val language = session.profile.language
        show(PuzzleUiState(session.builder.puzzle(session.profile.ageGroup), language))
        audio.narrator.speak(listOf(puzzleLine(language)))
    }

    private fun placePiece(state: PuzzleUiState) {
        val session = session ?: return
        val praise = audio.praise(state.nextSlot, state.language)
        val placed = state.copy(nextSlot = state.nextSlot + 1, triedPieces = emptySet(), feedback = praise)
        show(placed)
        if (placed.isComplete) {
            viewModelScope.launch {
                // Beri waktu untuk melihat gambar yang sudah utuh.
                delay(PRAISE_DURATION_MS)
                finish(session)
            }
        }
    }

    private fun retryPiece(state: PuzzleUiState, piece: Int) {
        val invitation = audio.inviteRetry(state.language, puzzleLine(state.language))
        show(state.copy(triedPieces = state.triedPieces + piece, feedback = invitation))
    }

    private fun show(puzzle: PuzzleUiState) {
        _uiState.value = GameUiState.Puzzling(puzzle)
    }

    private fun puzzleLine(language: LearningLanguage) =
        SpeechLine(puzzleQuestion[language], language, clip = "puzzle_tanya")

    private fun finish(session: Session) {
        _uiState.value = GameUiState.Finished(session.game, session.profile.nickname)
        audio.celebrate(session.profile.language)
        viewModelScope.launch {
            try {
                progress.recordCompleted(profileId, session.game)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (cause: Exception) {
                logger.error("Gagal menyimpan hasil $gameKey", cause)
            }
        }
    }

    companion object {
        fun factory(profileId: Long, gameKey: String, container: AppContainer): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    GameViewModel(
                        profileId = profileId,
                        gameKey = gameKey,
                        profiles = container.profileRepository,
                        progress = container.progressRepository,
                        loadBuilder = container::createGameBuilder,
                        audio = ActivityAudio(container.narrator, container.soundEffects),
                        logger = container.logger,
                    )
                }
            }
    }
}
