package com.whatskids.tv.feature.section

import com.whatskids.tv.domain.model.AppSection

sealed interface SectionUiState {
    data object Loading : SectionUiState
    data object NotFound : SectionUiState
    data class InDevelopment(val section: AppSection) : SectionUiState
}
