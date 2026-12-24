package com.whatskids.tv

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.whatskids.tv.core.database.WhatsKidsDatabase
import com.whatskids.tv.data.repository.RoomArtworkRepository
import com.whatskids.tv.data.repository.RoomHabitRepository
import com.whatskids.tv.data.repository.RoomProfileRepository
import com.whatskids.tv.data.repository.RoomProgressRepository
import com.whatskids.tv.data.repository.RoomUsageRepository
import com.whatskids.tv.data.repository.RoomVideoHistoryRepository
import com.whatskids.tv.domain.model.Artwork
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.NEW_ARTWORK_ID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val TEST_DATABASE = "uji-migrasi.db"

@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @get:Rule
    val helper = MigrationTestHelper(instrumentation, WhatsKidsDatabase::class.java)

    @Test
    fun profilesFromPhase2SurviveAndCanStoreProgress() = runBlocking {
        helper.createDatabase(TEST_DATABASE, 1).use { old ->
            old.execSQL(
                "INSERT INTO child_profiles (id, nickname, avatarKey, ageGroupKey, languageKey) " +
                    "VALUES (3, 'Budi', 'fox', '4-5', 'id')",
            )
        }
        helper.runMigrationsAndValidate(TEST_DATABASE, 6, true).close()

        val database = Room
            .databaseBuilder(instrumentation.targetContext, WhatsKidsDatabase::class.java, TEST_DATABASE)
            .build()
        try {
            val profile = RoomProfileRepository(database.profileDao()).observeProfiles().first().single()
            assertEquals("Budi", profile.nickname)

            val progress = RoomProgressRepository(database.lessonProgressDao())
            progress.recordSeen(profile.id, CatalogId.LETTERS, index = 4)
            progress.recordSeen(profile.id, CatalogId.LETTERS, index = 2)
            val saved = progress.observeProgress(profile.id).first().single()
            assertEquals(2, saved.lastIndex)
            assertEquals(5, saved.seenCount)

            val artworks = RoomArtworkRepository(database.artworkDao())
            val id = artworks.save(profile.id, Artwork(NEW_ARTWORK_ID, CatalogId.COLOR_FISH, "r....."))
            artworks.save(profile.id, Artwork(id, CatalogId.COLOR_FISH, "rb...."))
            val habits = RoomHabitRepository(database.habitCheckDao())
            repeat(2) { habits.check(profile.id, CatalogId.WASH_HANDS) }
            assertEquals(1, habits.observeChecks(profile.id).first().size)

            val videos = RoomVideoHistoryRepository(database.videoProgressDao())
            videos.savePosition(profile.id, CatalogId.VIDEO_COUNT, positionMs = 9_000, durationMs = 30_000)
            videos.setFavorite(profile.id, CatalogId.VIDEO_COUNT, isFavorite = true)
            val watched = videos.observeHistory(profile.id).first().single()
            assertEquals(9_000L, watched.positionMs)
            assertEquals(true, watched.isFavorite)

            // Data lama dianggap belum tersalin ke akun orang tua.
            assertEquals(true, database.syncDao().lessons(profile.id).single().isUnsent)
            RoomUsageRepository(database.parentalControlsDao()).addSeconds(profile.id, 90)
            assertEquals(90, RoomUsageRepository(database.parentalControlsDao()).observeUsage(profile.id).first().single().seconds)
            assertEquals("", database.syncDao().profiles().single().accountUid)

            assertEquals("rb....", artworks.observeArtworks(profile.id).first().single().cells)
        } finally {
            database.close()
        }
    }
}
