package com.whatskids.tv.feature.section

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.SectionId
import com.whatskids.tv.domain.repository.SectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class SectionViewModel(
    sectionKey: String,
    repository: SectionRepository,
    logger: Logger,
) : ViewModel() {

    val uiState: StateFlow<SectionUiState> = sectionState(sectionKey, repository)
        .catch { cause ->
            logger.error("Gagal memuat bagian $sectionKey", cause)
            emit(SectionUiState.NotFound)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = SectionUiState.Loading,
        )

    private fun sectionState(key: String, repository: SectionRepository): Flow<SectionUiState> {
        val id = SectionId.fromKey(key) ?: return flowOf(SectionUiState.NotFound)
        return repository.observeSection(id).map { section ->
            if (section == null) SectionUiState.NotFound else SectionUiState.InDevelopment(section)
        }
    }

    companion object {
        fun factory(
            sectionKey: String,
            repository: SectionRepository,
            logger: Logger,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { SectionViewModel(sectionKey, repository, logger) }
        }
    }
}
