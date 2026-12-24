package com.whatskids.tv.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.NewChildProfile
import com.whatskids.tv.domain.model.ProfileRules
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.domain.usecase.CreateProfileUseCase
import com.whatskids.tv.domain.usecase.UpdateProfileUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Formulir untuk anak baru, atau untuk mengubah [existing]. */
class AddProfileViewModel(
    private val profiles: ProfileRepository,
    private val logger: Logger,
    private val existing: ChildProfile? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AddProfileUiState(
            nickname = existing?.nickname.orEmpty(),
            avatar = existing?.avatar,
            ageGroup = existing?.ageGroup,
            language = existing?.language,
        ),
    )
    val uiState: StateFlow<AddProfileUiState> = _uiState.asStateFlow()

    /** Huruf pertama setiap kata otomatis besar. */
    fun onLetter(letter: Char) = _uiState.update { state ->
        if (state.nickname.length >= ProfileRules.MAX_NICKNAME_LENGTH) return@update state
        val startsWord = state.nickname.isEmpty() || state.nickname.last() == ' '
        val typed = if (startsWord) letter.uppercaseChar() else letter.lowercaseChar()
        state.copy(nickname = state.nickname + typed, message = null)
    }

    fun onSpace() = _uiState.update { state ->
        val allowed = state.nickname.isNotEmpty() &&
            state.nickname.last() != ' ' &&
            state.nickname.length < ProfileRules.MAX_NICKNAME_LENGTH
        if (allowed) state.copy(nickname = "${state.nickname} ") else state
    }

    fun onBackspace() = _uiState.update { it.copy(nickname = it.nickname.dropLast(1)) }

    fun onNameDone() = _uiState.update { state ->
        if (state.nickname.isBlank()) {
            state.copy(message = AddProfileMessage.NAME_REQUIRED)
        } else {
            state.copy(nickname = state.nickname.trim(), step = AddProfileStep.AVATAR, message = null)
        }
    }

    fun onAvatar(avatar: Avatar) = _uiState.update { it.copy(avatar = avatar, step = AddProfileStep.AGE) }

    fun onAgeGroup(ageGroup: AgeGroup) =
        _uiState.update { it.copy(ageGroup = ageGroup, step = AddProfileStep.LANGUAGE) }

    fun onLanguage(language: LearningLanguage) {
        val state = _uiState.value
        if (state.isSaving || state.savedProfileId != null) return
        val profile = NewChildProfile(
            nickname = state.nickname,
            avatar = state.avatar ?: return,
            ageGroup = state.ageGroup ?: return,
            language = language,
        )
        _uiState.update { it.copy(language = language, isSaving = true, message = null) }
        viewModelScope.launch { save(profile) }
    }

    fun onPreviousStep() = _uiState.update { state ->
        val previous = AddProfileStep.entries.getOrNull(state.step.ordinal - 1)
        if (previous == null || state.isSaving) state else state.copy(step = previous, message = null)
    }

    private suspend fun save(profile: NewChildProfile) {
        try {
            val id = if (existing == null) {
                CreateProfileUseCase(profiles)(profile)
            } else {
                UpdateProfileUseCase(profiles)(existing.id, profile)
                existing.id
            }
            _uiState.update { it.copy(isSaving = false, savedProfileId = id) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (cause: Exception) {
            logger.error("Gagal menyimpan profil", cause)
            _uiState.update { it.copy(isSaving = false, message = AddProfileMessage.SAVE_FAILED) }
        }
    }

    companion object {
        fun factory(
            profiles: ProfileRepository,
            logger: Logger,
            existing: ChildProfile? = null,
        ): ViewModelProvider.Factory =
            viewModelFactory { initializer { AddProfileViewModel(profiles, logger, existing) } }
    }
}
