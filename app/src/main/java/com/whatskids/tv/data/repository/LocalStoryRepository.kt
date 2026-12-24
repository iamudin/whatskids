package com.whatskids.tv.data.repository

import com.whatskids.tv.data.local.content.adventureStories
import com.whatskids.tv.data.local.content.calmStories
import com.whatskids.tv.data.local.content.habitGuides
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.Story
import com.whatskids.tv.domain.repository.StoryRepository

/** Cerita dan panduan kebiasaan asli WhatsKids yang selalu bisa dibaca tanpa internet. */
class LocalStoryRepository : StoryRepository {

    private val stories by lazy { (adventureStories + calmStories + habitGuides).associateBy { it.id } }

    override suspend fun getStory(id: CatalogId): Story? = stories[id]
}
