package com.whatskids.tv.data

import com.whatskids.tv.data.remote.CloudProgress
import com.whatskids.tv.data.remote.ProgressKind
import com.whatskids.tv.data.sync.merge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressMergeTest {

    private val older = progress(lastIndex = 1, seenCount = 9, completions = 1, updatedAt = 10)
    private val newer = progress(lastIndex = 4, seenCount = 5, completions = 3, updatedAt = 20)

    @Test
    fun newestPositionWinsAndCountsNeverGoDown() {
        val expected = progress(lastIndex = 4, seenCount = 9, completions = 3, updatedAt = 20)

        assertEquals(expected, merge(local = older, remote = newer, isLocalUnsent = true))
        assertEquals(expected, merge(local = newer, remote = older, isLocalUnsent = true))
    }

    @Test
    fun mergingTwiceChangesNothing() {
        val once = merge(older, newer, isLocalUnsent = true)

        assertEquals(once, merge(once, newer, isLocalUnsent = false))
    }

    @Test
    fun unsentFavoriteOnThisTvWins() {
        val liked = older.copy(isFavorite = true)

        assertTrue(merge(liked, newer, isLocalUnsent = true).isFavorite)
        assertFalse(merge(liked, newer, isLocalUnsent = false).isFavorite)
    }

    @Test
    fun habitsOnDifferentDaysAreSeparateDocuments() {
        val monday = CloudProgress(ProgressKind.HABIT, "wash_hands", epochDay = 1)

        assertNotEquals(monday.id, monday.copy(epochDay = 2).id)
        assertEquals("lesson_colors", older.id)
    }

    private fun progress(lastIndex: Int, seenCount: Int, completions: Int, updatedAt: Long) = CloudProgress(
        kind = ProgressKind.LESSON,
        itemKey = "colors",
        lastIndex = lastIndex,
        seenCount = seenCount,
        completions = completions,
        updatedAt = updatedAt,
    )
}
