package com.whatskids.tv.data

import com.whatskids.tv.data.repository.LocalCatalogRepository
import com.whatskids.tv.data.repository.LocalLessonRepository
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.Lesson
import com.whatskids.tv.domain.model.LessonVisual
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonContentTest {

    private val lessons = LocalLessonRepository()

    @Test
    fun everyPlayableTopicHasALesson() = runTest {
        playableTopics().forEach { assertNotNull("Materi $it belum ada", lessons.getLesson(it)) }
    }

    @Test
    fun itemIdsAreUniqueInsideEachLesson() = runTest {
        allLessons().forEach { lesson ->
            assertEquals(lesson.topic.key, lesson.items.size, lesson.items.map { it.id }.toSet().size)
        }
    }

    @Test
    fun everyTextExistsInBothLanguages() = runTest {
        allLessons().flatMap { it.items }.forEach { item ->
            LearningLanguage.entries.forEach { language ->
                val texts = listOfNotNull(item.title, item.speech, item.prompt, item.caption)
                assertTrue("Teks kosong pada ${item.id}", texts.all { it[language].isNotBlank() })
            }
        }
    }

    @Test
    fun lettersCoverAToZAndExampleWordsStartWithTheirLetter() = runTest {
        val items = checkNotNull(lessons.getLesson(CatalogId.LETTERS)).items

        assertEquals(('a'..'z').map { it.toString() }, items.map { it.id })
        items.forEach { item ->
            val letter = item.visual as LessonVisual.Letter
            LearningLanguage.entries.filter { letter.example?.get(it) != null }.forEach { language ->
                assertEquals(letter.letter, item.title[language].first())
            }
        }
    }

    @Test
    fun numbersCoverOneToTwenty() = runTest {
        val values = checkNotNull(lessons.getLesson(CatalogId.NUMBERS)).items
            .map { (it.visual as LessonVisual.Number).value }

        assertEquals((1..20).toList(), values)
    }

    private suspend fun playableTopics() = LocalCatalogRepository().observeItems().first()
        .filter { it.id.kind == CatalogKind.TOPIC && it.plannedPhase == null }
        .map { it.id }

    private suspend fun allLessons(): List<Lesson> = playableTopics().mapNotNull { lessons.getLesson(it) }
}
