package com.whatskids.tv.feature

import com.whatskids.tv.data.repository.LocalStoryRepository
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LessonProgress
import com.whatskids.tv.feature.choice.ActivityAudio
import com.whatskids.tv.feature.stories.StoryUiState
import com.whatskids.tv.feature.stories.StoryViewModel
import com.whatskids.tv.testing.FakeHabitRepository
import com.whatskids.tv.testing.FakeProfileRepository
import com.whatskids.tv.testing.FakeProgressRepository
import com.whatskids.tv.testing.MainDispatcherRule
import com.whatskids.tv.testing.RecordingEffects
import com.whatskids.tv.testing.RecordingLogger
import com.whatskids.tv.testing.RecordingNarrator
import com.whatskids.tv.testing.childProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class StoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val narrator = RecordingNarrator()
    private val habits = FakeHabitRepository()

    @Test
    fun everyPageIsReadAloudUntilTheEnd() {
        val progress = FakeProgressRepository()
        val viewModel = story("story_rabbit", progress)
        val total = viewModel.reading().total

        repeat(total - 1) { page ->
            assertEquals(viewModel.reading().page.text.id, narrator.lastLines.single().text)
            assertEquals("story_rabbit_${page + 1}", narrator.lastLines.single().clip)
            viewModel.onNext()
        }
        viewModel.onNext()

        assertEquals(StoryUiState.Finished(CatalogId.STORY_RABBIT, "Budi"), viewModel.uiState.value)
        assertEquals(1, progress.saved.single().completions)

        viewModel.onReadAgain()
        assertEquals(0, viewModel.reading().index)
    }

    @Test
    fun readingResumesAtTheLastPage() {
        val progress = FakeProgressRepository(listOf(LessonProgress(CatalogId.STORY_MOON, 3, 4, 0)))

        assertEquals(3, story("story_moon", progress).reading().index)
    }

    @Test
    fun previousStopsAtTheCover() {
        val viewModel = story("story_duck")
        viewModel.onPrevious()

        assertEquals(0, viewModel.reading().index)
    }

    @Test
    fun unknownStoryShowsNotFoundAndHidingStopsTheVoice() {
        assertEquals(StoryUiState.NotFound, story("tidak-ada").uiState.value)

        story("story_duck").onHidden()
        assertTrue(narrator.isStopped)
    }

    @Test
    fun habitIsRecordedOnlyWhenTheChildSaysItIsDone() {
        val progress = FakeProgressRepository()
        val viewModel = story("brush_teeth", progress)
        repeat(viewModel.reading().total) { viewModel.onNext() }

        assertEquals(StoryUiState.AskHabit(CatalogId.BRUSH_TEETH), viewModel.uiState.value)
        assertTrue(habits.saved.isEmpty())

        viewModel.onHabitDone()
        assertEquals(StoryUiState.Finished(CatalogId.BRUSH_TEETH, "Budi"), viewModel.uiState.value)
        assertEquals(CatalogId.BRUSH_TEETH, habits.saved.single().habit)
        // Kebiasaan tidak ikut muncul di baris Lanjutkan belajar.
        assertTrue(progress.saved.isEmpty())
    }

    private fun story(key: String, progress: FakeProgressRepository = FakeProgressRepository()) = StoryViewModel(
        profileId = 1,
        storyKey = key,
        profiles = FakeProfileRepository(listOf(childProfile(1))),
        stories = LocalStoryRepository(),
        progress = progress,
        habits = habits,
        audio = ActivityAudio(narrator, RecordingEffects()),
        logger = RecordingLogger(),
    )

    private fun StoryViewModel.reading() = uiState.value as StoryUiState.Reading
}
