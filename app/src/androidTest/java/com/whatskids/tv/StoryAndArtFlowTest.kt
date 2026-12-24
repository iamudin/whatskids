package com.whatskids.tv

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.PaintColor
import com.whatskids.tv.feature.common.ActivityTestTags
import com.whatskids.tv.feature.creative.ArtworkTestTags
import com.whatskids.tv.feature.creative.GalleryTestTags
import com.whatskids.tv.feature.stories.StoryTestTags
import com.whatskids.tv.testing.TvApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StoryAndArtFlowTest {

    @get:Rule
    val app = TvApp()

    private val remote = app.remote

    @Test
    fun childReadsAStoryToTheEnd() {
        app.openHome(AgeGroup.TWO_TO_THREE)
        app.openSection(CatalogId.STORIES)
        val card = app.card(CatalogId.STORY_RABBIT)
        remote.assertFocused(card).capture("30-dongeng").ok()

        val pages = runBlocking { checkNotNull(app.container.storyRepository.getStory(CatalogId.STORY_RABBIT)) }.pages
        pages.forEachIndexed { index, page ->
            remote.assertFocused(StoryTestTags.STAGE).assertText(page.text.id)
            if (index % 2 == 0) remote.capture("31-cerita-${index + 1}")
            remote.right()
        }
        remote.assertFocused(ActivityTestTags.DONE).assertText("Hebat, Budi!").ok()
        remote.assertFocused(card).assertDescription("1 bintang")
    }

    @Test
    fun coloringIsSavedToTheGalleryAndCanBeDeleted() {
        app.openHome(AgeGroup.FOUR_TO_FIVE)
        app.openSection(CatalogId.CREATIVE)
        val fish = app.card(CatalogId.COLOR_FISH)
        remote.assertFocused(fish).capture("32-kreasi").ok()

        remote.assertFocused(ArtworkTestTags.CANVAS).ok().right().ok()
        chooseColor(PaintColor.BLUE)
        remote.right().ok().capture("33-mewarnai")
        awaitCells("rrb")

        remote.back().assertFocused(fish)
        remote.down().awaitFocusIn(studio)
        app.moveInRow(studio, app.card(CatalogId.GALLERY))
        val artwork = GalleryTestTags.artwork(savedArtworks().single().id)
        remote.ok().assertFocused(artwork).capture("34-galeri").ok()

        remote.assertFocused(ArtworkTestTags.CANVAS).down()
        val palette = PaintColor.entries.map(ArtworkTestTags::color) + ArtworkTestTags.ERASER + ArtworkTestTags.DELETE
        app.moveInRow(palette, ArtworkTestTags.DELETE)
        remote.ok().assertFocused(ArtworkTestTags.DELETE_NO).capture("35-hapus").ok()
        remote.assertFocused(ArtworkTestTags.CANVAS)
        assertEquals(1, savedArtworks().size)

        remote.down()
        app.moveInRow(palette, ArtworkTestTags.DELETE)
        remote.ok().assertFocused(ArtworkTestTags.DELETE_NO).right().assertFocused(ArtworkTestTags.DELETE_YES).ok()
        remote.assertFocused(GalleryTestTags.BACK).ok().assertFocused(app.card(CatalogId.GALLERY))
    }

    @Test
    fun drawingMovesSquareBySquare() {
        app.openHome(AgeGroup.FOUR_TO_FIVE)
        app.openSection(CatalogId.CREATIVE)
        remote.assertFocused(app.card(CatalogId.COLOR_FISH)).down().awaitFocusIn(studio)
        app.moveInRow(studio, app.card(CatalogId.DRAWING))
        remote.ok().assertFocused(ArtworkTestTags.CANVAS)

        remote.right().right().down().ok()
        repeat(3) { remote.right().ok() }
        remote.capture("36-menggambar")
        awaitCells(".".repeat(18) + "rrrr")
    }

    private val studio = listOf(CatalogId.DRAWING, CatalogId.GALLERY, CatalogId.PATTERN).map(app::card)

    private fun chooseColor(color: PaintColor) {
        remote.down()
        app.moveInRow(PaintColor.entries.map(ArtworkTestTags::color), ArtworkTestTags.color(color))
        remote.ok().assertFocused(ArtworkTestTags.CANVAS)
    }

    private fun savedArtworks() =
        runBlocking { app.container.artworkRepository.observeArtworks(app.profileId).first() }

    private fun awaitCells(prefix: String) {
        repeat(30) {
            if (savedArtworks().singleOrNull()?.cells?.startsWith(prefix) == true) return
            Thread.sleep(100)
        }
        assertEquals(prefix, savedArtworks().singleOrNull()?.cells?.take(prefix.length))
    }
}
