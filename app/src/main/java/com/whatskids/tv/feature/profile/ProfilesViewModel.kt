package com.whatskids.tv.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.ProfileRules
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.feature.common.stateInViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

sealed interface ProfilesUiState {
    data object Loading : ProfilesUiState
    data object Error : ProfilesUiState
    data class Ready(val profiles: List<ChildProfile>, val canAdd: Boolean) : ProfilesUiState
}

class ProfilesViewModel(
    profiles: ProfileRepository,
    logger: Logger,
) : ViewModel() {

    val uiState: StateFlow<ProfilesUiState> = profiles.observeProfiles()
        .map<List<ChildProfile>, ProfilesUiState> { list ->
            ProfilesUiState.Ready(list, canAdd = list.size < ProfileRules.MAX_PROFILES)
        }
        .catch { cause ->
            logger.error("Gagal memuat daftar profil", cause)
            emit(ProfilesUiState.Error)
        }
        .stateInViewModel(this, ProfilesUiState.Loading)

    companion object {
        fun factory(profiles: ProfileRepository, logger: Logger): ViewModelProvider.Factory =
            viewModelFactory { initializer { ProfilesViewModel(profiles, logger) } }
    }
}
