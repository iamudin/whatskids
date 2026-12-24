package com.whatskids.tv.feature

import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.ProfileRules
import com.whatskids.tv.domain.usecase.CreateProfileUseCase
import com.whatskids.tv.feature.profile.AddProfileMessage
import com.whatskids.tv.feature.profile.AddProfileStep
import com.whatskids.tv.feature.profile.AddProfileViewModel
import com.whatskids.tv.testing.FakeProfileRepository
import com.whatskids.tv.testing.MainDispatcherRule
import com.whatskids.tv.testing.RecordingLogger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AddProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val profiles = FakeProfileRepository()
    private val logger = RecordingLogger()
    private val viewModel = AddProfileViewModel(CreateProfileUseCase(profiles), logger)
    private val state get() = viewModel.uiState.value

    @Test
    fun everyWordStartsWithACapital() {
        type("SITI")
        viewModel.onSpace()
        type("NUR")

        assertEquals("Siti Nur", state.nickname)
    }

    @Test
    fun nicknameCannotGrowPastTheLimit() {
        type("A".repeat(ProfileRules.MAX_NICKNAME_LENGTH + 5))

        assertEquals(ProfileRules.MAX_NICKNAME_LENGTH, state.nickname.length)
    }

    @Test
    fun spaceIsIgnoredAtTheStartAndWhenRepeated() {
        viewModel.onSpace()
        type("A")
        viewModel.onSpace()
        viewModel.onSpace()

        assertEquals("A ", state.nickname)
    }

    @Test
    fun emptyNameKeepsTheStepAndExplainsWhy() {
        viewModel.onNameDone()

        assertEquals(AddProfileStep.NAME, state.step)
        assertEquals(AddProfileMessage.NAME_REQUIRED, state.message)
    }

    @Test
    fun answeringEveryStepSavesTheProfile() {
        answerUntilLanguage()
        viewModel.onLanguage(LearningLanguage.ENGLISH)

        val saved = profiles.saved.single()
        assertEquals(saved.id, state.savedProfileId)
        assertEquals("Budi", saved.nickname)
        assertEquals(Avatar.FROG, saved.avatar)
        assertEquals(AgeGroup.FOUR_TO_FIVE, saved.ageGroup)
        assertEquals(LearningLanguage.ENGLISH, saved.language)
    }

    @Test
    fun pressingOkTwiceSavesOnlyOnce() {
        answerUntilLanguage()
        repeat(2) { viewModel.onLanguage(LearningLanguage.ENGLISH) }

        assertEquals(1, profiles.saved.size)
    }

    @Test
    fun failedSaveCanBeRetried() {
        profiles.failWrites = true
        answerUntilLanguage()
        viewModel.onLanguage(LearningLanguage.INDONESIAN)

        assertEquals(AddProfileMessage.SAVE_FAILED, state.message)
        assertNull(state.savedProfileId)
        assertEquals(1, logger.errors.size)

        profiles.failWrites = false
        viewModel.onLanguage(LearningLanguage.INDONESIAN)
        assertEquals(1, profiles.saved.size)
    }

    @Test
    fun goingBackKeepsTheAnswers() {
        answerUntilLanguage()
        viewModel.onPreviousStep()
        viewModel.onPreviousStep()

        assertEquals(AddProfileStep.AVATAR, state.step)
        assertEquals(Avatar.FROG, state.avatar)
        assertEquals("Budi", state.nickname)
    }

    private fun type(text: String) = text.forEach(viewModel::onLetter)

    private fun answerUntilLanguage() {
        type("BUDI")
        viewModel.onNameDone()
        viewModel.onAvatar(Avatar.FROG)
        viewModel.onAgeGroup(AgeGroup.FOUR_TO_FIVE)
    }
}
