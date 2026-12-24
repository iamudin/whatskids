package com.whatskids.tv.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.repository.ProfileRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

sealed interface SplashUiState {
    data object Loading : SplashUiState
    data class Finished(val hasProfiles: Boolean) : SplashUiState
}

class SplashViewModel(
    profiles: ProfileRepository,
    logger: Logger,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SplashUiState>(SplashUiState.Loading)
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            delay(MIN_DURATION_MS)
            val hasProfiles = profiles.observeProfiles()
                .map { it.isNotEmpty() }
                .catch { cause ->
                    logger.error("Gagal membaca profil saat splash", cause)
                    // Layar pemilihan profil yang menampilkan pesan error, bukan Welcome.
                    emit(true)
                }
                .first()
            _uiState.value = SplashUiState.Finished(hasProfiles)
        }
    }

    companion object {
        const val MIN_DURATION_MS = 1_500L

        fun factory(profiles: ProfileRepository, logger: Logger): ViewModelProvider.Factory =
            viewModelFactory { initializer { SplashViewModel(profiles, logger) } }
    }
}
