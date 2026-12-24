package com.whatskids.tv.feature.section

import com.whatskids.tv.domain.model.AppSection
import com.whatskids.tv.domain.model.SectionId
import com.whatskids.tv.testing.FakeSectionRepository
import com.whatskids.tv.testing.MainDispatcherRule
import com.whatskids.tv.testing.RecordingLogger
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SectionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val logger = RecordingLogger()
    private val games = AppSection(SectionId.GAMES, plannedPhase = 4)

    @Test
    fun knownSectionIsMarkedInDevelopment() = runTest {
        assertEquals(SectionUiState.InDevelopment(games), settledState("games", flowOf(listOf(games))))
    }

    @Test
    fun unknownKeyShowsNotFound() = runTest {
        assertEquals(SectionUiState.NotFound, settledState("tidak-ada", flowOf(listOf(games))))
    }

    @Test
    fun failureShowsNotFoundAndIsLogged() = runTest {
        val state = settledState("games", flow { throw IOException("rusak") })

        assertEquals(SectionUiState.NotFound, state)
        assertEquals(1, logger.errors.size)
    }

    private suspend fun settledState(key: String, source: Flow<List<AppSection>>): SectionUiState =
        SectionViewModel(key, FakeSectionRepository(source), logger)
            .uiState
            .first { it != SectionUiState.Loading }
}
