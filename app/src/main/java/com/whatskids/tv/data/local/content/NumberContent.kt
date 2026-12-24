package com.whatskids.tv.data.local.content

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.Lesson
import com.whatskids.tv.domain.model.LessonItem
import com.whatskids.tv.domain.model.LessonVisual
import com.whatskids.tv.domain.model.LocalizedText

private const val MAX_COUNTING = 10

/** Kata untuk angka 1 sampai 20, berurutan. */
private val numberWords = listOf(
    LocalizedText("Satu", "One"),
    LocalizedText("Dua", "Two"),
    LocalizedText("Tiga", "Three"),
    LocalizedText("Empat", "Four"),
    LocalizedText("Lima", "Five"),
    LocalizedText("Enam", "Six"),
    LocalizedText("Tujuh", "Seven"),
    LocalizedText("Delapan", "Eight"),
    LocalizedText("Sembilan", "Nine"),
    LocalizedText("Sepuluh", "Ten"),
    LocalizedText("Sebelas", "Eleven"),
    LocalizedText("Dua belas", "Twelve"),
    LocalizedText("Tiga belas", "Thirteen"),
    LocalizedText("Empat belas", "Fourteen"),
    LocalizedText("Lima belas", "Fifteen"),
    LocalizedText("Enam belas", "Sixteen"),
    LocalizedText("Tujuh belas", "Seventeen"),
    LocalizedText("Delapan belas", "Eighteen"),
    LocalizedText("Sembilan belas", "Nineteen"),
    LocalizedText("Dua puluh", "Twenty"),
)

internal fun numberLessons() = listOf(
    Lesson(CatalogId.NUMBERS, numberWords.mapIndexed { index, word -> number(index + 1, word) }),
    Lesson(CatalogId.COUNTING, (1..MAX_COUNTING).map(::counting)),
)

private fun number(value: Int, word: LocalizedText) = LessonItem(
    id = value.toString(),
    visual = LessonVisual.Number(value),
    title = word,
    speech = word,
    prompt = LocalizedText("Mana angka ${word.id.lowercase()}?", "Where is number ${word.en.lowercase()}?"),
)

/** Bintang dihitung satu per satu, lalu jumlahnya disebut. */
private fun counting(value: Int): LessonItem {
    val counted = numberWords.take(value)
    val total = numberWords[value - 1]
    val starsInEnglish = if (value == 1) "star" else "stars"
    return LessonItem(
        id = value.toString(),
        visual = LessonVisual.Count(value),
        title = LocalizedText("${total.id} bintang", "${total.en} $starsInEnglish"),
        speech = LocalizedText(
            id = counted.joinToString { it.id.lowercase() } + ". Ada ${total.id.lowercase()} bintang.",
            en = counted.joinToString { it.en.lowercase() } + ". ${total.en} $starsInEnglish.",
        ),
        prompt = LocalizedText("Ada berapa bintang?", "How many stars?"),
        optionVisual = LessonVisual.Number(value),
        promptVisual = LessonVisual.Count(value),
    )
}
