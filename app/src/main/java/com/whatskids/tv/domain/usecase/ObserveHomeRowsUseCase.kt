package com.whatskids.tv.domain.usecase

import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.CatalogRow
import com.whatskids.tv.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Baris konten Home yang cocok dengan usia anak. Baris kosong tidak dikirim ke layar.
 * Rekomendasi hanya berasal dari katalog terkurasi; faktor aktivitas menyusul setelah
 * progress belajar tersedia di Phase 3.
 */
class ObserveHomeRowsUseCase(private val catalog: CatalogRepository) {

    operator fun invoke(ageGroup: AgeGroup): Flow<List<CatalogRow>> =
        catalog.observeItems().map { items ->
            val suitable = items.filter { ageGroup in it.ageGroups }
            CatalogKind.entries
                .map { kind -> CatalogRow(kind, suitable.filter { it.id.kind == kind }) }
                .filter { it.items.isNotEmpty() }
        }
}
