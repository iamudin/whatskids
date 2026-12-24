package com.whatskids.tv.domain

import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.NewChildProfile
import com.whatskids.tv.domain.model.ProfileRules
import com.whatskids.tv.domain.usecase.CreateProfileUseCase
import com.whatskids.tv.testing.FakeProfileRepository
import com.whatskids.tv.testing.childProfile
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateProfileUseCaseTest {

    @Test
    fun nicknameIsTrimmedBeforeSaving() = runTest {
        val profiles = FakeProfileRepository()

        CreateProfileUseCase(profiles)(newProfile("  Budi "))

        assertEquals("Budi", profiles.saved.single().nickname)
    }

    @Test
    fun invalidProfilesAreRejected() = runTest {
        val full = FakeProfileRepository(List(ProfileRules.MAX_PROFILES) { childProfile(it + 1L) })

        assertTrue(isRejected(FakeProfileRepository(), "   "))
        assertTrue(isRejected(FakeProfileRepository(), "A".repeat(ProfileRules.MAX_NICKNAME_LENGTH + 1)))
        assertTrue(isRejected(full, "Budi"))
    }

    private suspend fun isRejected(profiles: FakeProfileRepository, nickname: String): Boolean = try {
        CreateProfileUseCase(profiles)(newProfile(nickname))
        false
    } catch (_: IllegalArgumentException) {
        true
    }

    private fun newProfile(nickname: String) =
        NewChildProfile(nickname, Avatar.CAT, AgeGroup.TWO_TO_THREE, LearningLanguage.INDONESIAN)
}
