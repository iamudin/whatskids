package com.whatskids.tv.feature

import com.whatskids.tv.domain.model.AccountProblem
import com.whatskids.tv.domain.model.ParentAccount
import com.whatskids.tv.domain.model.PinRules
import com.whatskids.tv.domain.repository.ParentLock
import com.whatskids.tv.domain.repository.PinCheck
import com.whatskids.tv.feature.parental.PinProblem
import com.whatskids.tv.feature.parental.PinUiState
import com.whatskids.tv.feature.parental.PinViewModel
import com.whatskids.tv.testing.FakeAccountRepository
import com.whatskids.tv.testing.MainDispatcherRule
import com.whatskids.tv.testing.RecordingLogger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PinViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeLock(var pin: String? = null) : ParentLock {
        var seconds = 0
        override val hasPin get() = pin != null
        override suspend fun setPin(pin: String) {
            this.pin = pin
        }

        override suspend fun check(pin: String) = when {
            seconds > 0 -> PinCheck.Locked(seconds)
            pin == this.pin -> PinCheck.Correct
            else -> PinCheck.Wrong
        }

        override fun lockedSeconds() = seconds
    }

    private val lock = FakeLock()
    private val account = FakeAccountRepository()

    @Test
    fun firstPinNeedsAnAdultAndMustBeRepeated() {
        val viewModel = gate()
        viewModel.type("11")
        assertEquals(PinProblem.WRONG_ANSWER, viewModel.uiState.value.problem)

        viewModel.answerQuestion()
        viewModel.type("1234")
        assertEquals(PinProblem.TOO_EASY, viewModel.uiState.value.problem)

        viewModel.type("4827")
        viewModel.type("4828")
        assertEquals(PinProblem.NOT_THE_SAME, viewModel.uiState.value.problem)
        assertFalse(lock.hasPin)

        viewModel.type("48274827")
        assertEquals(PinUiState.Unlocked, viewModel.uiState.value)
        assertEquals("4827", lock.pin)
    }

    @Test
    fun wrongPinStaysLocked() {
        lock.pin = "4827"
        val viewModel = gate()
        viewModel.type("0000")
        assertEquals(PinUiState.Enter(problem = PinProblem.WRONG_PIN), viewModel.uiState.value)

        viewModel.type("4827")
        assertEquals(PinUiState.Unlocked, viewModel.uiState.value)
    }

    @Test
    fun leavingTheAppLocksAgain() {
        lock.pin = "4827"
        val viewModel = gate()
        viewModel.type("4827")
        viewModel.lock()

        assertEquals(PinUiState.Enter(), viewModel.uiState.value)
    }

    @Test
    fun digitsAreIgnoredWhileWaiting() {
        lock.pin = "4827"
        lock.seconds = 30
        val viewModel = gate()
        viewModel.type("4827")

        assertEquals(PinUiState.Enter(lockedSeconds = 30), viewModel.uiState.value)
    }

    @Test
    fun forgottenPinNeedsTheAccountPassword() {
        lock.pin = "4827"
        account.account.value = ParentAccount("1", "ibu@contoh.test")
        val viewModel = gate()
        viewModel.onForgotPin()
        viewModel.onAccountPassword("salah")
        assertEquals(
            PinUiState.Recover(hasAccount = true, accountProblem = AccountProblem.WRONG_CREDENTIALS),
            viewModel.uiState.value,
        )

        viewModel.onAccountPassword("benar")
        viewModel.type("53915391")
        assertEquals("5391", lock.pin)
    }

    @Test
    fun withoutAnAccountTheRecoveryOnlyExplains() {
        lock.pin = "4827"
        val viewModel = gate()
        viewModel.onForgotPin()

        assertEquals(PinUiState.Recover(hasAccount = false), viewModel.uiState.value)
        assertTrue(viewModel.onBack())
        assertEquals(PinUiState.Enter(), viewModel.uiState.value)
    }

    @Test
    fun cancellingAPinChangeKeepsTheOldPin() {
        lock.pin = "4827"
        val viewModel = gate()
        viewModel.type("4827")
        viewModel.onChangePin()
        viewModel.type("53")

        assertTrue(viewModel.onBack())
        assertEquals(PinUiState.Unlocked, viewModel.uiState.value)
        assertEquals("4827", lock.pin)
    }

    @Test
    fun addingTheFirstChildIsFreeOnlyWithoutAPin() {
        assertEquals(PinUiState.Unlocked, gate(isPinRequired = false).uiState.value)

        lock.pin = "4827"
        assertEquals(PinUiState.Enter(), gate(isPinRequired = false).uiState.value)
    }

    @Test
    fun obviousPinsAreRejected() {
        listOf("0000", "7777", "1234", "6789", "4321").forEach { assertTrue(it, PinRules.isTooEasy(it)) }
        listOf("4827", "1235", "1122", "2468").forEach { assertFalse(it, PinRules.isTooEasy(it)) }
    }

    private fun gate(isPinRequired: Boolean = true) =
        PinViewModel(lock, account, RecordingLogger(), isPinRequired)

    private fun PinViewModel.type(digits: String) = digits.forEach { onDigit(it.digitToInt()) }

    private fun PinViewModel.answerQuestion() {
        val question = uiState.value as PinUiState.AdultCheck
        type((question.a * question.b).toString())
    }
}
