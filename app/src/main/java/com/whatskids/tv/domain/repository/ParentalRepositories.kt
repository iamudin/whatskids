package com.whatskids.tv.domain.repository

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.ChildSettings
import com.whatskids.tv.domain.model.DailyUsage
import com.whatskids.tv.domain.model.LearningLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ChildSettingsRepository {
    fun observeSettings(profileId: Long): Flow<ChildSettings>
    suspend fun setDailyLimit(profileId: Long, minutes: Int?)
    suspend fun setHiddenSections(profileId: Long, sections: Set<CatalogId>)
}

interface UsageRepository {
    /** Diurutkan dari hari terbaru. */
    fun observeUsage(profileId: Long): Flow<List<DailyUsage>>

    suspend fun addSeconds(profileId: Long, seconds: Int)

    /** Hanya berlaku hari ini. */
    suspend fun addBonus(profileId: Long, seconds: Int)

    fun today(): Long
}

/** Pengaturan aplikasi yang berlaku untuk seluruh TV. */
interface AppSettings {
    /** Bahasa antarmuka, terpisah dari bahasa belajar setiap anak. */
    val interfaceLanguage: StateFlow<LearningLanguage>

    /** Apakah video dari cloud boleh disimpan di TV supaya bisa ditonton tanpa internet. */
    val mayDownloadVideos: StateFlow<Boolean>

    fun setInterfaceLanguage(language: LearningLanguage)
    fun setMayDownloadVideos(isAllowed: Boolean)
}
