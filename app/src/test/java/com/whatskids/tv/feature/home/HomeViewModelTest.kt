package com.whatskids.tv.feature.home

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

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val logger = RecordingLogger()

    @Test
    fun sectionsAreShownWhenLoaded() = runTest {
        val sections = listOf(AppSection(SectionId.LEARNING, plannedPhase = 3))

        assertEquals(HomeUiState.Ready(sections), settledState(flowOf(sections)))
    }

    @Test
    fun emptyListShowsEmptyState() = runTest {
        assertEquals(HomeUiState.Empty, settledState(flowOf(emptyList())))
    }

    @Test
    fun failureShowsErrorStateAndIsLogged() = runTest {
        val state = settledState(flow { throw IOException("rusak") })

        assertEquals(HomeUiState.Error, state)
        assertEquals(1, logger.errors.size)
    }

    private suspend fun settledState(source: Flow<List<AppSection>>): HomeUiState =
        HomeViewModel(FakeSectionRepository(source), logger)
            .uiState
            .first { it != HomeUiState.Loading }
}
