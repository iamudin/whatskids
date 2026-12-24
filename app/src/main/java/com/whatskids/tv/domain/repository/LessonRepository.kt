package com.whatskids.tv.domain.repository

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.Lesson

interface LessonRepository {
    suspend fun getLesson(topic: CatalogId): Lesson?
}
