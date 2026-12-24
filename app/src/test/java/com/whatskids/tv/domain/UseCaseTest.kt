package com.whatskids.tv.domain

import com.whatskids.tv.data.repository.LocalCatalogRepository
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.NewChildProfile
import com.whatskids.tv.domain.model.ProfileRules
import com.whatskids.tv.domain.usecase.CreateProfileUseCase
import com.whatskids.tv.domain.usecase.ObserveHomeRowsUseCase
import com.whatskids.tv.testing.FakeCatalogRepository
import com.whatskids.tv.testing.FakeProfileRepository
import com.whatskids.tv.testing.childProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UseCaseTest {

    @Test
    fun topicsFollowTheChildsAge() = runTest {
        val rows = ObserveHomeRowsUseCase(LocalCatalogRepository())

        val young = topicIds(rows, AgeGroup.TWO_TO_THREE)
        val older = topicIds(rows, AgeGroup.FOUR_TO_FIVE)

        assertTrue(CatalogId.COLORS in young && CatalogId.LETTERS !in young)
        assertTrue(CatalogId.LETTERS in older && CatalogId.COLORS !in older)
    }

    @Test
    fun emptyRowsAreLeftOut() = runTest {
        val catalog = FakeCatalogRepository(flowOf(listOf(CatalogItem(CatalogId.GAMES, plannedPhase = 4))))

        val kinds = ObserveHomeRowsUseCase(catalog)(AgeGroup.TWO_TO_THREE).first().map { it.kind }

        assertEquals(listOf(CatalogKind.SECTION), kinds)
    }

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

    private suspend fun topicIds(rows: ObserveHomeRowsUseCase, age: AgeGroup): List<CatalogId> =
        rows(age).first().single { it.kind == CatalogKind.TOPIC }.items.map { it.id }

    private suspend fun isRejected(profiles: FakeProfileRepository, nickname: String): Boolean = try {
        CreateProfileUseCase(profiles)(newProfile(nickname))
        false
    } catch (_: IllegalArgumentException) {
        true
    }

    private fun newProfile(nickname: String) =
        NewChildProfile(nickname, Avatar.CAT, AgeGroup.TWO_TO_THREE, LearningLanguage.INDONESIAN)
}
