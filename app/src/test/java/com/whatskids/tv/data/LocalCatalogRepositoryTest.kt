package com.whatskids.tv.data

import com.whatskids.tv.data.repository.LocalCatalogRepository
import com.whatskids.tv.domain.model.CatalogId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalCatalogRepositoryTest {

    private val repository = LocalCatalogRepository()

    @Test
    fun everyCatalogIdHasExactlyOneItemInOrder() = runTest {
        assertEquals(CatalogId.entries.toList(), repository.observeItems().first().map { it.id })
    }

    @Test
    fun everyItemCanBeFoundByItsRouteKey() = runTest {
        CatalogId.entries.forEach { id ->
            assertEquals(id, CatalogId.fromKey(id.key))
            assertEquals(id, repository.observeItem(id).first()?.id)
        }
    }

    @Test
    fun unknownKeyReturnsNull() {
        assertNull(CatalogId.fromKey("tidak-ada"))
    }
}
