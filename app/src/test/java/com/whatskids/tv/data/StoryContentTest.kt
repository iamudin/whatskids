package com.whatskids.tv.data

import com.whatskids.tv.data.repository.LocalStoryRepository
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.STAGE_HEIGHT
import com.whatskids.tv.domain.model.STAGE_WIDTH
import com.whatskids.tv.domain.model.Story
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

private const val MAX_TEXT_LENGTH = 90

class StoryContentTest {

    @Test
    fun everyStoryAndHabitCardHasPages() = runTest {
        assertTrue(stories().all { it.pages.size >= 3 })
    }

    @Test
    fun charactersStayOnTheStage() = runTest {
        stories().forEach { story ->
            story.pages.flatMap { it.sprites }.forEach { sprite ->
                val isInside = sprite.x >= 0 && sprite.x + sprite.size <= STAGE_WIDTH &&
                    sprite.y >= 0 && sprite.y + sprite.size <= STAGE_HEIGHT
                assertTrue("${story.id}: $sprite keluar panggung", isInside)
            }
        }
    }

    @Test
    fun textIsShortEnoughForToddlersInBothLanguages() = runTest {
        stories().flatMap { it.pages }.forEach { page ->
            LearningLanguage.entries.map { page.text[it] }.forEach { text ->
                assertTrue(text, text.length in 1..MAX_TEXT_LENGTH)
            }
        }
    }

    private suspend fun stories(): List<Story> = CatalogId.entries
        .filter { it.kind == CatalogKind.STORY || it.kind == CatalogKind.HABIT }
        .map { id -> checkNotNull(LocalStoryRepository().getStory(id)) { "$id belum punya cerita" } }
}
