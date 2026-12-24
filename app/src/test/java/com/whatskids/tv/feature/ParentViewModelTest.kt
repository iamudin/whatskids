package com.whatskids.tv.feature

import com.whatskids.tv.domain.model.AccountProblem
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.DailyUsage
import com.whatskids.tv.domain.model.LessonProgress
import com.whatskids.tv.domain.model.VideoProgress
import com.whatskids.tv.domain.usecase.ObserveCatalogRowsUseCase
import com.whatskids.tv.feature.parental.AccountForm
import com.whatskids.tv.feature.parental.ParentOverlay
import com.whatskids.tv.feature.parental.ParentSources
import com.whatskids.tv.feature.parental.ParentUiState
import com.whatskids.tv.feature.parental.ParentViewModel
import com.whatskids.tv.testing.FakeAccountRepository
import com.whatskids.tv.testing.FakeAppSettings
import com.whatskids.tv.testing.FakeChildSettingsRepository
import com.whatskids.tv.testing.FakeHabitRepository
import com.whatskids.tv.testing.FakeProfileRepository
import com.whatskids.tv.testing.FakeUsageRepository
import com.whatskids.tv.testing.MainDispatcherRule
import com.whatskids.tv.testing.RecordingLogger
import com.whatskids.tv.testing.catalogSources
import com.whatskids.tv.testing.childProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ParentViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val profiles = FakeProfileRepository(listOf(childProfile(1), childProfile(2)))
    private val settings = FakeChildSettingsRepository()
    private val account = FakeAccountRepository()
    private val today = FakeHabitRepository.TODAY
    private var syncRequests = 0

    @Test
    fun reportCoversSevenDaysAndSeparatesVideos() = runTest {
        val viewModel = parent(childId = 2)
        val report = checkNotNull(viewModel.state().report)

        assertEquals(2L, report.child.id)
        assertEquals((today - 6..today).toList(), report.days.map { it.epochDay })
        assertEquals(600, report.days.last().seconds)
        assertEquals(listOf(CatalogId.COLORS), report.activities.map { it.item.id })
        assertEquals(listOf(CatalogId.VIDEO_COUNT), report.videos.map { it.item.id })
    }

    @Test
    fun lastSectionCannotBeHidden() = runTest {
        val viewModel = parent()
        val sections = CatalogId.entries.filter { it.kind == CatalogKind.SECTION }
        sections.forEach(viewModel::onToggleSection)
        assertEquals(sections.dropLast(1).toSet(), settings.saved.hiddenSections)

        viewModel.onToggleSection(sections.first())
        assertEquals(sections.drop(1).dropLast(1).toSet(), settings.saved.hiddenSections)
    }

    @Test
    fun deletingTheSelectedChildMovesToTheNext() = runTest {
        val viewModel = parent()
        viewModel.onOverlay(ParentOverlay.ConfirmDeleteChild(childProfile(1)))
        viewModel.onDeleteChild(childProfile(1))

        assertNull(viewModel.state().overlay)
        assertEquals(2L, viewModel.state().report?.child?.id)
        assertEquals(1, syncRequests)
    }

    @Test
    fun failedSignInKeepsTheFormOpen() = runTest {
        val viewModel = parent()
        viewModel.onOverlay(ParentOverlay.Account(AccountForm.SIGN_IN))
        viewModel.onSubmitAccount("ibu@contoh.test", "salah")
        assertEquals(
            ParentOverlay.Account(AccountForm.SIGN_IN, problem = AccountProblem.WRONG_CREDENTIALS),
            viewModel.state().overlay,
        )

        viewModel.onSubmitAccount("ibu@contoh.test", "benar")
        assertNull(viewModel.state().overlay)
        assertEquals("ibu@contoh.test", account.account.value?.email)
    }

    private fun TestScope.parent(childId: Long = 1): ParentViewModel {
        val sources = catalogSources(
            progress = listOf(LessonProgress(CatalogId.COLORS, 1, 2, 0)),
            videos = listOf(VideoProgress(CatalogId.VIDEO_COUNT, 5_000, 30_000, false, 1)),
        )
        val viewModel = ParentViewModel(
            sources = ParentSources(
                profiles = profiles,
                settings = settings,
                usage = FakeUsageRepository(listOf(DailyUsage(today, 600), DailyUsage(today - 30, 60))),
                habits = FakeHabitRepository(),
                catalog = ObserveCatalogRowsUseCase(sources),
                account = account,
                app = FakeAppSettings(),
            ),
            logger = RecordingLogger(),
            requestSync = { syncRequests++ },
            syncStatus = null,
            initialChildId = childId,
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    private fun ParentViewModel.state(): ParentUiState = checkNotNull(uiState.value)
}
