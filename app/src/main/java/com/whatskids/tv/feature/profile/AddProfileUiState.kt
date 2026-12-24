package com.whatskids.tv.feature.profile

import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.LearningLanguage

/** Satu pertanyaan per layar, supaya mudah diisi dengan remote. */
enum class AddProfileStep { NAME, AVATAR, AGE, LANGUAGE }

enum class AddProfileMessage { NAME_REQUIRED, SAVE_FAILED }

data class AddProfileUiState(
    val step: AddProfileStep = AddProfileStep.NAME,
    val nickname: String = "",
    val avatar: Avatar? = null,
    val ageGroup: AgeGroup? = null,
    val language: LearningLanguage? = null,
    val message: AddProfileMessage? = null,
    val isSaving: Boolean = false,
    val savedProfileId: Long? = null,
)
