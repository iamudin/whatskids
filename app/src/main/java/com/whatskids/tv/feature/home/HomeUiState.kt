package com.whatskids.tv.feature.home

import com.whatskids.tv.domain.model.AppSection

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data object Empty : HomeUiState
    data object Error : HomeUiState
    data class Ready(val sections: List<AppSection>) : HomeUiState
}
