package com.whatskids.tv

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.RowKind
import com.whatskids.tv.domain.model.VideoProgress
import com.whatskids.tv.feature.activities.MoveTestTags
import com.whatskids.tv.feature.cinema.VideoTestTags
import com.whatskids.tv.feature.common.ActivityTestTags
import com.whatskids.tv.feature.common.catalogCardTag
import com.whatskids.tv.feature.stories.StoryTestTags
import com.whatskids.tv.testing.TvApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VideoAndMoveFlowTest {

    @get:Rule
    val app = TvApp()

    private val remote = app.remote

    @Test
    fun videoPlaysSeeksAndIsRemembered() {
        app.openHome(AgeGroup.TWO_TO_THREE)
        app.openSection(CatalogId.CINEMA)
        val card = app.card(CatalogId.VIDEO_COUNT)
        remote.assertFocused(card).capture("40-video").ok()

        remote.assertFocused(VideoTestTags.PLAY)
        awaitVideo("video berjalan") { it.positionMs > 0 }
        // Tanpa disentuh, kontrol menghilang dan fokus pindah ke video. Tombol apa pun memunculkannya.
        remote.assertFocused(VideoTestTags.VIDEO).up().assertFocused(VideoTestTags.PLAY)
        remote.right().assertFocused(VideoTestTags.FORWARD).ok()
        remote.right().assertFocused(VideoTestTags.SUBTITLES).ok()
        remote.awaitAny(VideoTestTags.SUBTITLE)
        remote.capture("41-pemutar")
        remote.right().assertFocused(VideoTestTags.FAVORITE).ok()
        awaitVideo("jadi kesukaan") { it.isFavorite }

        remote.assertFocused(VideoTestTags.VIDEO)
        remote.ok().assertFocused(VideoTestTags.PLAY).assertDescription("Putar")
        remote.back()
        awaitVideo("posisi tersimpan") { it.positionMs >= 10_000 }
        remote.assertFocused(card)
        remote.up().assertFocused(catalogCardTag(RowKind.FAVORITE_VIDEO, CatalogId.VIDEO_COUNT))
    }

    @Test
    fun videoEndsWithACelebration() {
        app.openHome(AgeGroup.TWO_TO_THREE)
        app.openSection(CatalogId.CINEMA)
        remote.assertFocused(app.card(CatalogId.VIDEO_COUNT)).ok().assertFocused(VideoTestTags.PLAY)
        awaitVideo("video berjalan") { it.positionMs > 0 }
        remote.assertFocused(VideoTestTags.VIDEO).up().assertFocused(VideoTestTags.PLAY)
        remote.right().assertFocused(VideoTestTags.FORWARD)
        repeat(3) { remote.ok() }
        remote.assertFocused(ActivityTestTags.DONE).assertText("Hebat, Budi!")
        awaitVideo("tercatat selesai") { it.completions == 1 }
    }

    @Test
    fun movingPausesAndSkips() {
        app.openHome(AgeGroup.TWO_TO_THREE)
        app.openSection(CatalogId.ACTIVITIES)
        remote.assertFocused(app.card(CatalogId.MOVE_WARMUP)).capture("42-aktivitas").ok()
        remote.assertFocused(MoveTestTags.STAGE).ok().assertText("Istirahat dulu").capture("43-bergerak")
        val left = remote.textOf(MoveTestTags.SECONDS)
        Thread.sleep(2_500)
        assertTrue(left == remote.textOf(MoveTestTags.SECONDS))
        repeat(5) { step ->
            remote.right().assertText("${step + 2} dari 6")
        }
        remote.right().assertFocused(ActivityTestTags.DONE).ok()
        remote.assertFocused(app.card(CatalogId.MOVE_WARMUP)).assertDescription("1 bintang")
    }

    @Test
    fun habitIsCheckedOffForToday() {
        app.openHome(AgeGroup.TWO_TO_THREE)
        app.openSection(CatalogId.ACTIVITIES)
        remote.assertFocused(app.card(CatalogId.MOVE_WARMUP)).down()
        val habits = listOf(CatalogId.TIDY_TOYS, CatalogId.BRUSH_TEETH, CatalogId.WASH_HANDS).map(app::card)
        app.moveInRow(habits, habits.last())
        remote.ok()
        repeat(4) { page ->
            remote.assertFocused(StoryTestTags.STAGE).assertText("${page + 1} dari 4").right()
        }
        remote.assertFocused(StoryTestTags.HABIT_DONE).capture("44-kebiasaan").ok()
        remote.assertFocused(ActivityTestTags.DONE).ok()
        remote.assertFocused(habits.last()).assertDescription("Sudah dilakukan hari ini")
    }

    private fun awaitVideo(what: String, condition: (VideoProgress) -> Boolean) {
        repeat(150) {
            val history = runBlocking { app.container.videoHistoryRepository.observeHistory(app.profileId).first() }
            if (history.any(condition)) return
            Thread.sleep(100)
        }
        throw AssertionError("Tidak tercapai: $what")
    }
}
