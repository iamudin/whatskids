package com.whatskids.tv.domain.repository

import com.whatskids.tv.domain.model.Artwork
import kotlinx.coroutines.flow.Flow

interface ArtworkRepository {

    /** Diurutkan dari yang paling baru diubah. */
    fun observeArtworks(profileId: Long): Flow<List<Artwork>>

    suspend fun getArtwork(id: Long): Artwork?

    /** Mengembalikan id karya, termasuk untuk karya baru. */
    suspend fun save(profileId: Long, artwork: Artwork): Long

    suspend fun delete(id: Long)
}
