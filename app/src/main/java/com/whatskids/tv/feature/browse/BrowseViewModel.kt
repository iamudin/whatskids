package com.whatskids.tv.feature.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.CatalogId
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

sealed interface BrowseUiState {
    data object Loading : BrowseUiState
    data object Error : BrowseUiState
    data class Ready(val section: CatalogId, val nickname: String, val rows: List<CatalogRow>) : BrowseUiState
}

/** Layar daftar untuk satu bagian menu utama, misalnya Belajar atau Bermain. */
class BrowseViewModel(
    profileId: Long,
    sectionKey: String,
    profiles: ProfileRepository,
    catalogRows: ObserveCatalogRowsUseCase,
    logger: Logger,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<BrowseUiState> = profiles.observeProfile(profileId)
        .flatMapLatest { profile -> readyState(CatalogId.fromKey(sectionKey), profile, catalogRows) }
        .catch { cause ->
            logger.error("Gagal memuat isi bagian $sectionKey", cause)
            emit(BrowseUiState.Error)
        }
        .stateInViewModel(this, BrowseUiState.Loading)

    private fun readyState(
        section: CatalogId?,
        profile: ChildProfile?,
        rows: ObserveCatalogRowsUseCase,
    ): Flow<BrowseUiState> =
        if (section == null || profile == null) {
            flowOf(BrowseUiState.Error)
        } else {
            rows.section(section, profile).map {
                if (it.isEmpty()) BrowseUiState.Error else BrowseUiState.Ready(section, profile.nickname, it)
            }
        }

    companion object {
        fun factory(
            profileId: Long,
            sectionKey: String,
            profiles: ProfileRepository,
            catalogRows: ObserveCatalogRowsUseCase,
            logger: Logger,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { BrowseViewModel(profileId, sectionKey, profiles, catalogRows, logger) }
        }
    }
}
