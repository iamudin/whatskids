package com.whatskids.tv.feature.creative

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.Artwork
import com.whatskids.tv.domain.repository.ArtworkRepository
import com.whatskids.tv.feature.common.stateInViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

sealed interface GalleryUiState {
    data object Loading : GalleryUiState
    data object Empty : GalleryUiState
    data object Error : GalleryUiState
    data class Ready(val artworks: List<Artwork>) : GalleryUiState
}

class GalleryViewModel(
    profileId: Long,
    artworks: ArtworkRepository,
    logger: Logger,
) : ViewModel() {

    val uiState: StateFlow<GalleryUiState> = artworks.observeArtworks(profileId)
        .map { list -> if (list.isEmpty()) GalleryUiState.Empty else GalleryUiState.Ready(list) }
        .catch { cause ->
            logger.error("Gagal memuat galeri", cause)
            emit(GalleryUiState.Error)
        }
        .stateInViewModel(this, GalleryUiState.Loading)

    companion object {
        fun factory(
            profileId: Long,
            artworks: ArtworkRepository,
            logger: Logger,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { GalleryViewModel(profileId, artworks, logger) }
        }
    }
}
