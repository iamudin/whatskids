package com.whatskids.tv.domain.repository

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.Story

interface StoryRepository {
    suspend fun getStory(id: CatalogId): Story?
}
