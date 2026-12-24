package com.whatskids.tv.di

import com.whatskids.tv.BuildConfig
import com.whatskids.tv.core.common.AndroidLogger
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.data.repository.LocalSectionRepository
import com.whatskids.tv.domain.repository.SectionRepository

/** Satu-satunya tempat dependency aplikasi dirakit. Kelas lain menerimanya lewat constructor. */
interface AppContainer {
    val logger: Logger
    val sectionRepository: SectionRepository
}

class DefaultAppContainer : AppContainer {

    override val logger: Logger = AndroidLogger(isDebug = BuildConfig.DEBUG)

    override val sectionRepository: SectionRepository by lazy { LocalSectionRepository() }
}
