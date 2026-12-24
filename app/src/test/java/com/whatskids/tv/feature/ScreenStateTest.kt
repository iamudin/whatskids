package com.whatskids.tv.feature

import com.whatskids.tv.data.repository.LocalCatalogRepository
import com.whatskids.tv.data.repository.LocalLessonRepository
import com.whatskids.tv.data.repository.LocalStoryRepository
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.ProfileRules
import com.whatskids.tv.domain.repository.CatalogRepository
import com.whatskids.tv.domain.usecase.ObserveCatalogRowsUseCase
import com.whatskids.tv.feature.comingsoon.ComingSoonUiState
import com.whatskids.tv.feature.comingsoon.ComingSoonViewModel
import com.whatskids.tv.feature.home.HomeUiState
import com.whatskids.tv.feature.home.HomeViewModel
import com.whatskids.tv.feature.profile.ProfilesUiState
import com.whatskids.tv.feature.profile.ProfilesViewModel
import com.whatskids.tv.feature.splash.SplashUiState
import com.whatskids.tv.feature.splash.SplashViewModel
import com.whatskids.tv.testing.FakeCatalogRepository
import com.whatskids.tv.testing.FakeProfileRepository
import com.whatskids.tv.testing.FakeProgressRepository
import com.whatskids.tv.testing.MainDispatcherRule
import com.whatskids.tv.testing.RecordingLogger
import com.whatskids.tv.testing.childProfile
import java.io.IOException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ScreenStateTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val logger = RecordingLogger()
    private val catalogRows = ObserveCatalogRowsUseCase(
        LocalCatalogRepository(),
        LocalLessonRepository(),
        LocalStoryRepository(),
        FakeProgressRepository(),
    )

    @Test
    fun splashKnowsWhetherAProfileExists() = runTest {
        assertEquals(SplashUiState.Finished(false), splash(FakeProfileRepository()))
        assertEquals(SplashUiState.Finished(true), splash(FakeProfileRepository(listOf(childProfile(1)))))
    }

    @Test
    fun splashStillFinishesWhenTheDatabaseFails() = runTest {
        assertEquals(SplashUiState.Finished(true), splash(FakeProfileRepository().apply { failReads = true }))
        assertEquals(1, logger.errors.size)
    }

    @Test
    fun addCardDisappearsWhenProfilesAreFull() = runTest {
        val almostFull = List(ProfileRules.MAX_PROFILES - 1) { childProfile(it + 1L) }
        val full = almostFull + childProfile(99)

        assertTrue((profilesState(FakeProfileRepository(almostFull)) as ProfilesUiState.Ready).canAdd)
        assertFalse((profilesState(FakeProfileRepository(full)) as ProfilesUiState.Ready).canAdd)
    }

    @Test
    fun profilesShowErrorWhenTheDatabaseFails() = runTest {
        assertEquals(ProfilesUiState.Error, profilesState(FakeProfileRepository().apply { failReads = true }))
    }

    @Test
    fun homeShowsTheChosenProfile() = runTest {
        val profiles = FakeProfileRepository(listOf(childProfile(1), childProfile(2)))

        val state = home(profileId = 2, profiles) as HomeUiState.Ready

        assertEquals(2L, state.profile.id)
        assertTrue(state.rows.isNotEmpty())
    }

    @Test
    fun homeShowsErrorForAMissingProfile() = runTest {
        assertEquals(HomeUiState.Error, home(profileId = 5, FakeProfileRepository()))
    }

    @Test
    fun comingSoonDescribesTheItemOrSaysNotFound() = runTest {
        assertEquals(
            ComingSoonUiState.InDevelopment(CatalogId.CINEMA, phase = 6),
            comingSoon("cinema", LocalCatalogRepository()),
        )
        assertEquals(ComingSoonUiState.NotFound, comingSoon("tidak-ada", LocalCatalogRepository()))
        assertEquals(
            ComingSoonUiState.NotFound,
            comingSoon("cinema", FakeCatalogRepository(flow { throw IOException("rusak") })),
        )
    }

    private suspend fun splash(profiles: FakeProfileRepository) =
        SplashViewModel(profiles, logger).uiState.settled(SplashUiState.Loading)

    private suspend fun profilesState(profiles: FakeProfileRepository) =
        ProfilesViewModel(profiles, logger).uiState.settled(ProfilesUiState.Loading)

    private suspend fun home(profileId: Long, profiles: FakeProfileRepository) =
        HomeViewModel(profileId, profiles, catalogRows, logger).uiState.settled(HomeUiState.Loading)

    private suspend fun comingSoon(key: String, catalog: CatalogRepository) =
        ComingSoonViewModel(key, catalog, logger).uiState.settled(ComingSoonUiState.Loading)

    private suspend fun <T> StateFlow<T>.settled(loading: T): T = first { it != loading }
}
