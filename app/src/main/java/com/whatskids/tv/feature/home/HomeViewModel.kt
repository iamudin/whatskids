package com.whatskids.tv.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogRow
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.RowKind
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

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data object Error : HomeUiState
    data class Ready(val profile: ChildProfile, val rows: List<CatalogRow>) : HomeUiState {
        /** Tidak pernah kosong: Parent Mode selalu menyisakan satu bagian. */
        val sections: List<CatalogId>
            get() = rows.first { it.kind == RowKind.SECTION }.cards.map { it.item.id }
    }
}

class HomeViewModel(
    profileId: Long,
    profiles: ProfileRepository,
    catalogRows: ObserveCatalogRowsUseCase,
    logger: Logger,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = profiles.observeProfile(profileId)
        .flatMapLatest { profile -> readyState(profile, catalogRows) }
        .catch { cause ->
            logger.error("Gagal memuat Home", cause)
            emit(HomeUiState.Error)
        }
        .stateInViewModel(this, HomeUiState.Loading)

    /** Profil yang sudah tidak ada diperlakukan sebagai error: layar menawarkan pilih profil lagi. */
    private fun readyState(profile: ChildProfile?, rows: ObserveCatalogRowsUseCase): Flow<HomeUiState> =
        if (profile == null) {
            flowOf(HomeUiState.Error)
        } else {
            rows.home(profile).map { HomeUiState.Ready(profile, it) }
        }

    companion object {
        fun factory(
            profileId: Long,
            profiles: ProfileRepository,
            catalogRows: ObserveCatalogRowsUseCase,
            logger: Logger,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { HomeViewModel(profileId, profiles, catalogRows, logger) }
        }
    }
}
