package com.whatskids.tv.di

import android.content.Context
import com.whatskids.tv.BuildConfig
import com.whatskids.tv.core.common.AndroidLogger
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.core.database.WhatsKidsDatabase
import com.whatskids.tv.data.repository.LocalCatalogRepository
import com.whatskids.tv.data.repository.RoomProfileRepository
import com.whatskids.tv.domain.repository.CatalogRepository
import com.whatskids.tv.domain.repository.ProfileRepository

/** Satu-satunya tempat dependency aplikasi dirakit. Kelas lain menerimanya lewat constructor. */
interface AppContainer {
    val logger: Logger
    val catalogRepository: CatalogRepository
    val profileRepository: ProfileRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    internal val database: WhatsKidsDatabase by lazy { WhatsKidsDatabase.create(context) }

    override val logger: Logger = AndroidLogger(isDebug = BuildConfig.DEBUG)

    override val catalogRepository: CatalogRepository by lazy { LocalCatalogRepository() }

    override val profileRepository: ProfileRepository by lazy { RoomProfileRepository(database.profileDao()) }
}
