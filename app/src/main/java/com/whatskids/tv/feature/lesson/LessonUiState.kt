package com.whatskids.tv.feature.lesson

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.LessonItem
import com.whatskids.tv.feature.choice.ChoiceUiState

sealed interface LessonUiState {
    data object Loading : LessonUiState
    data object NotFound : LessonUiState

    /** [secondLanguage] terisi bila setiap kata ditampilkan dalam dua bahasa. */
    data class Exploring(
        val topic: CatalogId,
        val item: LessonItem,
        val index: Int,
        val total: Int,
        val language: LearningLanguage,
        val secondLanguage: LearningLanguage? = null,
        val repeatCount: Int = 0,
    ) : LessonUiState

    data class Quiz(val choice: ChoiceUiState) : LessonUiState

    data class Finished(val topic: CatalogId, val nickname: String) : LessonUiState
}
