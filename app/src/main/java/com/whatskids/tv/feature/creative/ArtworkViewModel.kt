package com.whatskids.tv.feature.creative

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.core.media.Narrator
import com.whatskids.tv.core.media.SpeechLine
import com.whatskids.tv.di.AppContainer
import com.whatskids.tv.domain.model.Artwork
import com.whatskids.tv.domain.model.BLANK_CELL
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.DRAWING_COLUMNS
import com.whatskids.tv.domain.model.DRAWING_ROWS
import com.whatskids.tv.domain.model.NEW_ARTWORK_ID
import com.whatskids.tv.domain.model.PaintColor
import com.whatskids.tv.domain.repository.ArtworkRepository
import com.whatskids.tv.domain.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface ArtworkUiState {
    data object Loading : ArtworkUiState
    data object NotFound : ArtworkUiState
    data object Deleted : ArtworkUiState

    /** [color] null berarti penghapus. [cursor] adalah bagian gambar yang sedang ditunjuk. */
    data class Painting(
        val artwork: Artwork,
        val cursor: Int = 0,
        val color: PaintColor? = PaintColor.RED,
        val isConfirmingDelete: Boolean = false,
        val hasSaveError: Boolean = false,
    ) : ArtworkUiState {
        val isDrawing: Boolean get() = artwork.template == CatalogId.DRAWING
    }
}

enum class PaintDirection { LEFT, RIGHT, UP, DOWN }

/** Mewarnai dan menggambar. Setiap goresan langsung tersimpan, jadi tidak ada tombol simpan. */
class ArtworkViewModel(
    private val profileId: Long,
    private val source: ArtworkSource,
    private val profiles: ProfileRepository,
    private val artworks: ArtworkRepository,
    private val narrator: Narrator,
    private val logger: Logger,
) : ViewModel() {

    private val saveLock = Mutex()
    private var profile: ChildProfile? = null

    private val _uiState = MutableStateFlow<ArtworkUiState>(ArtworkUiState.Loading)
    val uiState: StateFlow<ArtworkUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { open() }
    }

    /**
     * Mengembalikan false bila penunjuk sudah di tepi, supaya fokus boleh keluar dari gambar.
     * Pada gambar mewarnai, kiri dan kanan berkeliling ke semua bagian.
     */
    fun onMove(direction: PaintDirection): Boolean {
        val state = painting() ?: return false
        val target = if (state.isDrawing) state.nextSquare(direction) else state.nextRegion(direction)
        if (target == null) return false
        _uiState.value = state.copy(cursor = target)
        return true
    }

    fun onPaint() {
        val state = painting() ?: return
        val painted = state.artwork.painted(state.cursor, state.color?.code ?: BLANK_CELL)
        if (painted == state.artwork) return
        _uiState.value = state.copy(artwork = painted)
        viewModelScope.launch { save() }
    }

    fun onColor(color: PaintColor?) {
        val state = painting() ?: return
        _uiState.value = state.copy(color = color)
        val language = profile?.language ?: return
        if (color != null) narrator.speak(listOf(SpeechLine(color.label[language], language)))
    }

    fun onAskDelete() = updatePainting { it.copy(isConfirmingDelete = true) }

    fun onCancelDelete() = updatePainting { it.copy(isConfirmingDelete = false) }

    fun onConfirmDelete() {
        viewModelScope.launch {
            attempt("menghapus karya") {
                saveLock.withLock {
                    val id = painting()?.artwork?.id ?: NEW_ARTWORK_ID
                    if (id != NEW_ARTWORK_ID) artworks.delete(id)
                    _uiState.value = ArtworkUiState.Deleted
                }
            }
        }
    }

    override fun onCleared() = narrator.stop()

    private suspend fun open() {
        val isOpened = attempt("membuka karya") {
            profile = profiles.observeProfile(profileId).first()
            val artwork = if (source.artworkId == NEW_ARTWORK_ID) blankArtwork() else artworks.getArtwork(source.artworkId)
            _uiState.value =
                if (profile == null || artwork == null) ArtworkUiState.NotFound else ArtworkUiState.Painting(artwork)
        }
        if (!isOpened) _uiState.value = ArtworkUiState.NotFound
    }

    private fun blankArtwork(): Artwork? {
        val template = CatalogId.fromKey(source.templateKey) ?: return null
        val cellCount = when (template) {
            CatalogId.DRAWING -> DRAWING_COLUMNS * DRAWING_ROWS
            else -> coloringTemplates[template]?.regions?.size ?: return null
        }
        return Artwork(NEW_ARTWORK_ID, template, BLANK_CELL.toString().repeat(cellCount))
    }

    /** Bergiliran, supaya goresan cepat tidak membuat dua karya baru. */
    private suspend fun save() = saveLock.withLock {
        val artwork = painting()?.artwork ?: return@withLock
        val isSaved = attempt("menyimpan karya") {
            val id = withContext(NonCancellable) { artworks.save(profileId, artwork) }
            updatePainting { it.copy(artwork = it.artwork.copy(id = id)) }
        }
        updatePainting { it.copy(hasSaveError = !isSaved) }
    }

    private suspend fun attempt(action: String, block: suspend () -> Unit): Boolean = try {
        block()
        true
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (cause: Exception) {
        logger.error("Gagal $action", cause)
        false
    }

    private fun painting() = _uiState.value as? ArtworkUiState.Painting

    private fun updatePainting(change: (ArtworkUiState.Painting) -> ArtworkUiState.Painting) =
        _uiState.update { if (it is ArtworkUiState.Painting) change(it) else it }

    private fun ArtworkUiState.Painting.nextRegion(direction: PaintDirection): Int? {
        val count = artwork.cells.length
        return when (direction) {
            PaintDirection.LEFT -> (cursor - 1 + count) % count
            PaintDirection.RIGHT -> (cursor + 1) % count
            PaintDirection.UP, PaintDirection.DOWN -> null
        }
    }

    private fun ArtworkUiState.Painting.nextSquare(direction: PaintDirection): Int? {
        val column = cursor % DRAWING_COLUMNS
        val row = cursor / DRAWING_COLUMNS
        return when (direction) {
            PaintDirection.LEFT -> if (column > 0) cursor - 1 else cursor
            PaintDirection.RIGHT -> if (column < DRAWING_COLUMNS - 1) cursor + 1 else cursor
            PaintDirection.UP -> if (row > 0) cursor - DRAWING_COLUMNS else cursor
            PaintDirection.DOWN -> if (row < DRAWING_ROWS - 1) cursor + DRAWING_COLUMNS else null
        }
    }

    companion object {
        fun factory(profileId: Long, source: ArtworkSource, container: AppContainer): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    ArtworkViewModel(
                        profileId = profileId,
                        source = source,
                        profiles = container.profileRepository,
                        artworks = container.artworkRepository,
                        narrator = container.narrator,
                        logger = container.logger,
                    )
                }
            }
    }
}

/** Karya lama bila [artworkId] terisi, atau lembar baru dari [templateKey]. */
data class ArtworkSource(val templateKey: String, val artworkId: Long = NEW_ARTWORK_ID)
