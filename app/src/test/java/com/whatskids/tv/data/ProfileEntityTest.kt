package com.whatskids.tv.data

import com.whatskids.tv.data.local.ProfileEntity
import com.whatskids.tv.data.local.toDomain
import com.whatskids.tv.data.local.toEntity
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.NewChildProfile
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileEntityTest {

    @Test
    fun profileSurvivesTheRoundTrip() {
        val new = NewChildProfile("Budi", Avatar.FOX, AgeGroup.FOUR_TO_FIVE, LearningLanguage.ENGLISH)

        val stored = new.toEntity(updatedAt = 1).copy(id = 7).toDomain()

        assertEquals(7L, stored.id)
        assertEquals(new, NewChildProfile(stored.nickname, stored.avatar, stored.ageGroup, stored.language))
    }

    @Test
    fun unknownValuesFallBackToSafeDefaults() {
        val stored = ProfileEntity(1, "Budi", avatarKey = "naga", ageGroupKey = "9", languageKey = "xx").toDomain()

        assertEquals(Avatar.CAT, stored.avatar)
        assertEquals(AgeGroup.TWO_TO_THREE, stored.ageGroup)
        assertEquals(LearningLanguage.INDONESIAN, stored.language)
    }
}
