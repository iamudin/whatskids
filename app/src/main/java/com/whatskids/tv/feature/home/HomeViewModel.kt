package com.whatskids.tv.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.AppSection
import com.whatskids.tv.domain.repository.SectionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    repository: SectionRepository,
    logger: Logger,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = repository.observeSections()
        .map(::toUiState)
        .catch { cause ->
            logger.error("Gagal memuat menu utama", cause)
            emit(HomeUiState.Error)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = HomeUiState.Loading,
        )

    private fun toUiState(sections: List<AppSection>): HomeUiState =
        if (sections.isEmpty()) HomeUiState.Empty else HomeUiState.Ready(sections)

    companion object {
        fun factory(
            repository: SectionRepository,
            logger: Logger,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { HomeViewModel(repository, logger) }
        }
    }
}
