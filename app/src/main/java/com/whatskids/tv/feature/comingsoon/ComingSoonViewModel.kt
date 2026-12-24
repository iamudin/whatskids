package com.whatskids.tv.feature.comingsoon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.repository.CatalogRepository
import com.whatskids.tv.feature.common.stateInViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

sealed interface ComingSoonUiState {
    data object Loading : ComingSoonUiState
    data object NotFound : ComingSoonUiState
    data class InDevelopment(val id: CatalogId, val phase: Int) : ComingSoonUiState
}

class ComingSoonViewModel(
    itemKey: String,
    catalog: CatalogRepository,
    logger: Logger,
) : ViewModel() {

    val uiState: StateFlow<ComingSoonUiState> = itemState(itemKey, catalog)
        .catch { cause ->
            logger.error("Gagal memuat item $itemKey", cause)
            emit(ComingSoonUiState.NotFound)
        }
        .stateInViewModel(this, ComingSoonUiState.Loading)

    private fun itemState(key: String, catalog: CatalogRepository): Flow<ComingSoonUiState> {
        val id = CatalogId.fromKey(key) ?: return flowOf(ComingSoonUiState.NotFound)
        return catalog.observeItem(id).map { item ->
            item?.plannedPhase?.let { ComingSoonUiState.InDevelopment(id, it) } ?: ComingSoonUiState.NotFound
        }
    }

    companion object {
        fun factory(itemKey: String, catalog: CatalogRepository, logger: Logger): ViewModelProvider.Factory =
            viewModelFactory { initializer { ComingSoonViewModel(itemKey, catalog, logger) } }
    }
}
