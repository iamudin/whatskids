package com.whatskids.tv.domain.model

import kotlin.random.Random

data class ChoiceOption(val id: String, val visual: LessonVisual)

/**
 * Satu soal pilihan bergambar, dipakai oleh kuis pelajaran dan mini games.
 *
 * [speech] dibacakan sebagai pertanyaan, sedangkan [prompt] tampil di layar. [clip] adalah nama
 * rekaman penggantinya bila ada.
 */
data class ChoiceRound(
    val prompt: LocalizedText,
    val options: List<ChoiceOption>,
    val answerId: String,
    val promptVisual: LessonVisual? = null,
    val speech: LocalizedText = prompt,
    val clip: String? = null,
)

/** Anak yang lebih kecil mendapat soal lebih sedikit dengan pilihan lebih sedikit. */
class QuizBuilder(private val random: Random = Random.Default) {

    fun build(lesson: Lesson, ageGroup: AgeGroup): List<ChoiceRound> {
        val (roundCount, optionCount) = when (ageGroup) {
            AgeGroup.TWO_TO_THREE -> 3 to 2
            AgeGroup.FOUR_TO_FIVE -> 5 to 3
        }
        return lesson.items.shuffled(random).take(roundCount).map { target ->
            val others = lesson.items.filter { it.id != target.id }.shuffled(random).take(optionCount - 1)
            ChoiceRound(
                prompt = target.prompt,
                options = (others + target).shuffled(random).map { ChoiceOption(it.id, it.optionVisual) },
                answerId = target.id,
                promptVisual = target.promptVisual,
                clip = "${lesson.topic.key}_${target.id}_tanya",
            )
        }
    }
}
