package com.whatskids.tv.data.repository

import android.content.Context
import androidx.core.content.edit
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.repository.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val LANGUAGE = "interface_language"
private const val DOWNLOADS = "download_videos"

/** Berisi pilihan tampilan saja. PIN dan kredensial tidak pernah disimpan di sini. */
class PreferencesAppSettings(context: Context) : AppSettings {

    private val preferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    private val _interfaceLanguage = MutableStateFlow(savedLanguage())
    override val interfaceLanguage: StateFlow<LearningLanguage> = _interfaceLanguage.asStateFlow()

    private val _mayDownloadVideos = MutableStateFlow(preferences.getBoolean(DOWNLOADS, false))
    override val mayDownloadVideos: StateFlow<Boolean> = _mayDownloadVideos.asStateFlow()

    override fun setInterfaceLanguage(language: LearningLanguage) {
        preferences.edit { putString(LANGUAGE, language.key) }
        _interfaceLanguage.value = language
    }

    override fun setMayDownloadVideos(isAllowed: Boolean) {
        preferences.edit { putBoolean(DOWNLOADS, isAllowed) }
        _mayDownloadVideos.value = isAllowed
    }

    private fun savedLanguage(): LearningLanguage {
        val key = preferences.getString(LANGUAGE, null)
        return LearningLanguage.entries.find { it.key == key } ?: LearningLanguage.INDONESIAN
    }
}
