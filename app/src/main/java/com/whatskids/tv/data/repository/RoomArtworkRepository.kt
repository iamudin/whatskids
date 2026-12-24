package com.whatskids.tv.data.repository

import com.whatskids.tv.data.local.ArtworkDao
import com.whatskids.tv.data.local.ArtworkEntity
import com.whatskids.tv.domain.model.Artwork
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.NEW_ARTWORK_ID
import com.whatskids.tv.domain.repository.ArtworkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomArtworkRepository(
    private val dao: ArtworkDao,
    private val now: () -> Long = System::currentTimeMillis,
) : ArtworkRepository {

    override fun observeArtworks(profileId: Long): Flow<List<Artwork>> =
        dao.observeByProfile(profileId).map { list -> list.mapNotNull { it.toDomain() } }

    override suspend fun getArtwork(id: Long): Artwork? = dao.find(id)?.toDomain()

    override suspend fun save(profileId: Long, artwork: Artwork): Long {
        if (artwork.id == NEW_ARTWORK_ID) {
            return dao.insert(ArtworkEntity(NEW_ARTWORK_ID, profileId, artwork.template.key, artwork.cells, now()))
        }
        dao.update(artwork.id, artwork.cells, now())
        return artwork.id
    }

    override suspend fun delete(id: Long) = dao.delete(id)

    /** Karya dari gambar yang sudah tidak ada di aplikasi dilewati. */
    private fun ArtworkEntity.toDomain(): Artwork? =
        CatalogId.fromKey(templateKey)?.let { Artwork(id, it, cells) }
}
