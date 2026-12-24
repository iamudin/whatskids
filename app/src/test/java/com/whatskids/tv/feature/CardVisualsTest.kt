package com.whatskids.tv.feature

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.feature.common.visuals
import org.junit.Assert.assertEquals
import org.junit.Test

class CardVisualsTest {

    /** Judul yang sama berarti sebuah isi bawaan lupa diberi tampilan dan memakai pengganti video cloud. */
    @Test
    fun everyBuiltInItemHasItsOwnTitle() {
        val titles = CatalogId.entries.map { it.visuals().titleRes }

        assertEquals(CatalogId.entries.size, titles.toSet().size)
    }
}
