package com.whatskids.tv.feature.parental

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.di.AppContainer
import com.whatskids.tv.domain.model.AccountProblem
import com.whatskids.tv.domain.model.AccountResult
import com.whatskids.tv.domain.model.PinRules
import com.whatskids.tv.domain.repository.AccountRepository
import com.whatskids.tv.domain.repository.ParentLock
import com.whatskids.tv.domain.repository.PinCheck
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Jawaban soal selalu dua angka: 6×6=36 sampai 9×9=81. */
private const val ANSWER_LENGTH = 2

enum class PinProblem { WRONG_PIN, WRONG_ANSWER, TOO_EASY, NOT_THE_SAME, FAILED }

/** Angka yang diketik hanya ada di memori ViewModel. Layar menerima jumlahnya saja. */
sealed interface PinUiState {
    val typedCount: Int get() = 0
    val problem: PinProblem? get() = null

    /** Soal hitungan sebelum PIN pertama dibuat, supaya bukan anak yang menentukan PIN. */
    data class AdultCheck(
        val a: Int,
        val b: Int,
        override val typedCount: Int = 0,
        override val problem: PinProblem? = null,
    ) : PinUiState

    data class Create(
        val isRepeating: Boolean = false,
        val isChanging: Boolean = false,
        override val typedCount: Int = 0,
        override val problem: PinProblem? = null,
    ) : PinUiState

    data class Enter(
        val lockedSeconds: Int = 0,
        override val typedCount: Int = 0,
        override val problem: PinProblem? = null,
    ) : PinUiState

    data class Recover(
        val hasAccount: Boolean,
        val isBusy: Boolean = false,
        val accountProblem: AccountProblem? = null,
    ) : PinUiState

    data object Unlocked : PinUiState
}

/**
 * Menjaga satu layar. Kunci terbuka hanya selama layar itu ada: meninggalkannya, atau meninggalkan
 * aplikasi, selalu meminta PIN lagi. Bila [isPinRequired] false, layar tanpa PIN langsung terbuka.
 */
class PinViewModel(
    private val lock: ParentLock,
    private val account: AccountRepository,
    private val logger: Logger,
    isPinRequired: Boolean,
    private val random: Random = Random.Default,
) : ViewModel() {

    private val needsLock = isPinRequired || lock.hasPin
    private var typed = ""
    private var firstPin = ""
    private var countdown: Job? = null

    private val _uiState = MutableStateFlow(if (needsLock) lockedState() else PinUiState.Unlocked)
    val uiState: StateFlow<PinUiState> = _uiState.asStateFlow()

    init {
        startCountdown()
    }

    fun onDigit(digit: Int) {
        val state = _uiState.value
        val length = if (state is PinUiState.AdultCheck) ANSWER_LENGTH else PinRules.LENGTH
        val isLocked = state is PinUiState.Enter && state.lockedSeconds > 0
        if (isLocked || typed.length >= length) return
        typed += digit
        _uiState.update { it.typing(typed.length) }
        if (typed.length == length) viewModelScope.launch { submit() }
    }

    fun onBackspace() {
        typed = typed.dropLast(1)
        _uiState.update { it.typing(typed.length) }
    }

    fun onForgotPin() = show(PinUiState.Recover(hasAccount = account.account.value != null))

    /** Pemilik akun yang membuktikan diri boleh membuat PIN baru. */
    fun onAccountPassword(password: String) {
        val state = _uiState.value as? PinUiState.Recover ?: return
        if (state.isBusy) return
        _uiState.value = state.copy(isBusy = true, accountProblem = null)
        viewModelScope.launch {
            when (val result = account.confirmPassword(password)) {
                AccountResult.Success -> show(PinUiState.Create())
                is AccountResult.Failed ->
                    _uiState.value = state.copy(isBusy = false, accountProblem = result.problem)
            }
        }
    }

    fun onChangePin() {
        if (_uiState.value == PinUiState.Unlocked) show(PinUiState.Create(isChanging = true))
    }

    /** Mengembalikan true bila tombol Back sudah ditangani di sini. */
    fun onBack(): Boolean = when (val state = _uiState.value) {
        is PinUiState.Recover -> show(lockedState()).let { true }
        is PinUiState.Create -> if (state.isChanging) show(PinUiState.Unlocked).let { true } else false
        else -> false
    }

    /** Dipanggil saat aplikasi ditinggalkan. */
    fun lock() {
        if (needsLock || lock.hasPin) show(lockedState())
        startCountdown()
    }

    private suspend fun submit() {
        val entered = typed
        when (val state = _uiState.value) {
            is PinUiState.AdultCheck ->
                if (entered.toInt() == state.a * state.b) {
                    show(PinUiState.Create())
                } else {
                    show(newQuestion().copy(problem = PinProblem.WRONG_ANSWER))
                }
            is PinUiState.Create -> create(state, entered)
            is PinUiState.Enter -> attempt { enter(entered) }
            else -> Unit
        }
    }

    private suspend fun create(state: PinUiState.Create, entered: String) = when {
        !state.isRepeating && PinRules.isTooEasy(entered) -> show(state.copy(problem = PinProblem.TOO_EASY))
        !state.isRepeating -> {
            firstPin = entered
            show(state.copy(isRepeating = true, problem = null))
        }
        entered != firstPin -> show(state.copy(isRepeating = false, problem = PinProblem.NOT_THE_SAME))
        else -> attempt {
            lock.setPin(entered)
            firstPin = ""
            show(PinUiState.Unlocked)
        }
    }

    private suspend fun enter(entered: String) = when (val result = lock.check(entered)) {
        PinCheck.Correct -> show(PinUiState.Unlocked)
        PinCheck.Wrong -> show(PinUiState.Enter(problem = PinProblem.WRONG_PIN))
        is PinCheck.Locked -> {
            show(PinUiState.Enter(lockedSeconds = result.seconds))
            startCountdown()
        }
    }

    private suspend fun attempt(block: suspend () -> Unit) {
        try {
            block()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (cause: Exception) {
            logger.error("Kunci orang tua gagal", cause)
            show(lockedStateOrCreate().withFailure())
        }
    }

    private fun startCountdown() {
        countdown?.cancel()
        countdown = viewModelScope.launch {
            while (lock.lockedSeconds() > 0) {
                updateEnter(lock.lockedSeconds())
                delay(1_000)
            }
            updateEnter(0)
        }
    }

    private fun updateEnter(seconds: Int) = _uiState.update {
        if (it is PinUiState.Enter) it.copy(lockedSeconds = seconds) else it
    }

    private fun lockedState(): PinUiState =
        if (lock.hasPin) PinUiState.Enter(lockedSeconds = lock.lockedSeconds()) else newQuestion()

    /** Kegagalan menyimpan PIN baru tidak boleh mengulang dari soal hitungan. */
    private fun lockedStateOrCreate(): PinUiState =
        _uiState.value.takeIf { it is PinUiState.Create } ?: lockedState()

    private fun newQuestion() = PinUiState.AdultCheck(random.nextInt(6, 10), random.nextInt(6, 10))

    private fun show(state: PinUiState) {
        typed = ""
        _uiState.value = state.typing(0, keepProblem = true)
    }

    private fun PinUiState.withFailure(): PinUiState = when (this) {
        is PinUiState.Create -> copy(isRepeating = false, problem = PinProblem.FAILED)
        is PinUiState.Enter -> copy(problem = PinProblem.FAILED)
        else -> this
    }

    private fun PinUiState.typing(count: Int, keepProblem: Boolean = count == 0): PinUiState {
        val shown = problem.takeIf { keepProblem }
        return when (this) {
            is PinUiState.AdultCheck -> copy(typedCount = count, problem = shown)
            is PinUiState.Create -> copy(typedCount = count, problem = shown)
            is PinUiState.Enter -> copy(typedCount = count, problem = shown)
            else -> this
        }
    }

    companion object {
        fun factory(container: AppContainer, isPinRequired: Boolean): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                PinViewModel(container.parentLock, container.accountRepository, container.logger, isPinRequired)
            }
        }
    }
}
