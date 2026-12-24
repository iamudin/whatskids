package com.whatskids.tv.domain.model

import kotlin.random.Random

data class QuizQuestion(
    val target: LessonItem,
    val options: List<LessonItem>,
)

/** Anak yang lebih kecil mendapat soal lebih sedikit dengan pilihan lebih sedikit. */
class QuizBuilder(private val random: Random = Random.Default) {

    fun build(lesson: Lesson, ageGroup: AgeGroup): List<QuizQuestion> {
        val (questionCount, optionCount) = when (ageGroup) {
            AgeGroup.TWO_TO_THREE -> 3 to 2
            AgeGroup.FOUR_TO_FIVE -> 5 to 3
        }
        return lesson.items.shuffled(random).take(questionCount).map { target ->
            val others = lesson.items.filter { it.id != target.id }.shuffled(random).take(optionCount - 1)
            QuizQuestion(target, (others + target).shuffled(random))
        }
    }
}
