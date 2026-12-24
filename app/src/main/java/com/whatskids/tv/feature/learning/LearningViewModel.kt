package com.whatskids.tv.feature.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.CatalogRow
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.domain.usecase.ObserveCatalogRowsUseCase
import com.whatskids.tv.feature.common.stateInViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

sealed interface LearningUiState {
    data object Loading : LearningUiState
    data object Error : LearningUiState
    data class Ready(val nickname: String, val rows: List<CatalogRow>) : LearningUiState
}

class LearningViewModel(
    profileId: Long,
    profiles: ProfileRepository,
    catalogRows: ObserveCatalogRowsUseCase,
    logger: Logger,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<LearningUiState> = profiles.observeProfile(profileId)
        .flatMapLatest { profile -> readyState(profile, catalogRows) }
        .catch { cause ->
            logger.error("Gagal memuat daftar topik", cause)
            emit(LearningUiState.Error)
        }
        .stateInViewModel(this, LearningUiState.Loading)

    private fun readyState(profile: ChildProfile?, rows: ObserveCatalogRowsUseCase): Flow<LearningUiState> =
        if (profile == null) {
            flowOf(LearningUiState.Error)
        } else {
            rows.learning(profile).map {
                if (it.isEmpty()) LearningUiState.Error else LearningUiState.Ready(profile.nickname, it)
            }
        }

    companion object {
        fun factory(
            profileId: Long,
            profiles: ProfileRepository,
            catalogRows: ObserveCatalogRowsUseCase,
            logger: Logger,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { LearningViewModel(profileId, profiles, catalogRows, logger) }
        }
    }
}
