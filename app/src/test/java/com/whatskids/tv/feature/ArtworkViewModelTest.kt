package com.whatskids.tv.feature

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.DRAWING_COLUMNS
import com.whatskids.tv.domain.model.DRAWING_ROWS
import com.whatskids.tv.domain.model.PaintColor
import com.whatskids.tv.feature.creative.ArtworkSource
import com.whatskids.tv.feature.creative.ArtworkUiState
import com.whatskids.tv.feature.creative.ArtworkViewModel
import com.whatskids.tv.feature.creative.PaintDirection
import com.whatskids.tv.feature.creative.coloringTemplates
import com.whatskids.tv.testing.FakeArtworkRepository
import com.whatskids.tv.testing.FakeProfileRepository
import com.whatskids.tv.testing.MainDispatcherRule
import com.whatskids.tv.testing.RecordingLogger
import com.whatskids.tv.testing.RecordingNarrator
import com.whatskids.tv.testing.childProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ArtworkViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val artworks = FakeArtworkRepository()
    private val narrator = RecordingNarrator()

    @Test
    fun everyColoringCardHasATemplate() {
        val cards = CatalogId.entries.filter { it.kind == CatalogKind.COLORING }

        assertEquals(cards.toSet(), coloringTemplates.keys)
    }

    @Test
    fun openingAPageDoesNotCreateAnArtworkUntilItIsPainted() {
        val viewModel = artwork("color_fish")
        assertTrue(artworks.saved.isEmpty())

        viewModel.onPaint()
        viewModel.onMove(PaintDirection.RIGHT)
        viewModel.onColor(PaintColor.BLUE)
        viewModel.onPaint()

        assertEquals("rb", artworks.saved.single().cells.take(2))
        assertEquals("Biru", narrator.lastLines.single().text)
    }

    @Test
    fun regionsWrapAroundAndDownLeavesTheCanvas() {
        val viewModel = artwork("color_fish")

        assertTrue(viewModel.onMove(PaintDirection.LEFT))
        assertEquals(viewModel.painting().artwork.cells.lastIndex, viewModel.painting().cursor)
        assertTrue(viewModel.onMove(PaintDirection.RIGHT))
        assertEquals(0, viewModel.painting().cursor)
        assertFalse(viewModel.onMove(PaintDirection.DOWN))
    }

    @Test
    fun drawingCursorStaysInsideAndLeavesOnlyFromTheBottomRow() {
        val viewModel = artwork("drawing")
        assertEquals(DRAWING_COLUMNS * DRAWING_ROWS, viewModel.painting().artwork.cells.length)

        viewModel.onMove(PaintDirection.LEFT)
        viewModel.onMove(PaintDirection.UP)
        assertEquals(0, viewModel.painting().cursor)
        repeat(DRAWING_ROWS - 1) { assertTrue(viewModel.onMove(PaintDirection.DOWN)) }
        assertFalse(viewModel.onMove(PaintDirection.DOWN))
    }

    @Test
    fun eraserClearsASinglePart() {
        val viewModel = artwork("color_house")
        viewModel.onPaint()
        viewModel.onColor(null)
        viewModel.onPaint()

        assertTrue(viewModel.painting().artwork.isBlank)
    }

    @Test
    fun savedArtworkCanBeContinuedAndDeletedAfterConfirmation() {
        artwork("color_car").onPaint()
        val id = artworks.saved.single().id
        val viewModel = artwork("color_car", id)
        assertEquals('r', viewModel.painting().artwork.cells.first())

        viewModel.onAskDelete()
        viewModel.onCancelDelete()
        assertEquals(1, artworks.saved.size)

        viewModel.onAskDelete()
        viewModel.onConfirmDelete()
        assertEquals(ArtworkUiState.Deleted, viewModel.uiState.value)
        assertTrue(artworks.saved.isEmpty())
    }

    @Test
    fun failedSaveKeepsThePaintAndRecoversOnTheNextStroke() {
        artworks.failWrites = true
        val viewModel = artwork("color_fish")
        viewModel.onPaint()
        assertTrue(viewModel.painting().hasSaveError)
        assertEquals('r', viewModel.painting().artwork.cells.first())

        artworks.failWrites = false
        viewModel.onMove(PaintDirection.RIGHT)
        viewModel.onPaint()
        assertFalse(viewModel.painting().hasSaveError)
        assertEquals("rr", artworks.saved.single().cells.take(2))
    }

    @Test
    fun unknownTemplateOrArtworkShowsNotFound() {
        assertEquals(ArtworkUiState.NotFound, artwork("tidak-ada").uiState.value)
        assertEquals(ArtworkUiState.NotFound, artwork("color_fish", id = 77).uiState.value)
    }

    private fun artwork(key: String, id: Long = 0) = ArtworkViewModel(
        profileId = 1,
        source = ArtworkSource(key, id),
        profiles = FakeProfileRepository(listOf(childProfile(1))),
        artworks = artworks,
        narrator = narrator,
        logger = RecordingLogger(),
    )

    private fun ArtworkViewModel.painting() = uiState.value as ArtworkUiState.Painting
}
