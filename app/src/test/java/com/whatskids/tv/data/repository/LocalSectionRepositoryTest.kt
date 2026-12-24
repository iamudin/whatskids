package com.whatskids.tv.data.repository

import com.whatskids.tv.domain.model.SectionId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalSectionRepositoryTest {

    private val repository = LocalSectionRepository()

    @Test
    fun menuFollowsTheAgreedOrder() = runTest {
        val ids = repository.observeSections().first().map { it.id }

        assertEquals(
            listOf(
                SectionId.LEARNING,
                SectionId.GAMES,
                SectionId.CINEMA,
                SectionId.STORIES,
                SectionId.CREATIVE,
                SectionId.ACTIVITIES,
            ),
            ids,
        )
    }

    @Test
    fun everySectionIdCanBeLookedUp() = runTest {
        SectionId.entries.forEach { id ->
            assertEquals(id, repository.observeSection(id).first()?.id)
            assertEquals(id, SectionId.fromKey(id.key))
        }
    }

    @Test
    fun unknownKeyReturnsNull() {
        assertNull(SectionId.fromKey("tidak-ada"))
    }
}
