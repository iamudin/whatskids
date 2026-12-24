package com.whatskids.tv.data.repository

import com.whatskids.tv.data.local.content.letterLesson
import com.whatskids.tv.data.local.content.numberLessons
import com.whatskids.tv.data.local.content.pictureLessons
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.Lesson
import com.whatskids.tv.domain.repository.LessonRepository

/** Materi bawaan aplikasi, sehingga belajar selalu bisa dilakukan tanpa internet. */
class LocalLessonRepository : LessonRepository {

    private val lessons: Map<CatalogId, Lesson> by lazy {
        (listOf(letterLesson()) + numberLessons() + pictureLessons()).associateBy { it.topic }
    }

    override suspend fun getLesson(topic: CatalogId): Lesson? = lessons[topic]
}
