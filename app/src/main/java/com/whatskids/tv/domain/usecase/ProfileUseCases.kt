package com.whatskids.tv.domain.usecase

import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.NewChildProfile
import com.whatskids.tv.domain.model.ProfileRules
import com.whatskids.tv.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.first

class CreateProfileUseCase(private val profiles: ProfileRepository) {

    /** Mengembalikan id profil baru, atau melempar IllegalArgumentException bila tidak valid. */
    suspend operator fun invoke(profile: NewChildProfile): Long {
        val nickname = validNickname(profile.nickname)
        require(profiles.observeProfiles().first().size < ProfileRules.MAX_PROFILES) { "Profil sudah penuh" }
        return profiles.addProfile(profile.copy(nickname = nickname))
    }
}

class UpdateProfileUseCase(private val profiles: ProfileRepository) {

    suspend operator fun invoke(id: Long, profile: NewChildProfile) = profiles.updateProfile(
        ChildProfile(id, validNickname(profile.nickname), profile.avatar, profile.ageGroup, profile.language),
    )
}

private fun validNickname(typed: String): String {
    val nickname = typed.trim()
    require(nickname.isNotEmpty()) { "Nama panggilan kosong" }
    require(nickname.length <= ProfileRules.MAX_NICKNAME_LENGTH) { "Nama panggilan terlalu panjang" }
    return nickname
}
