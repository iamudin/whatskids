package com.whatskids.tv.domain.model

data class LocalizedText(val id: String, val en: String) {

    operator fun get(language: LearningLanguage): String = when (language) {
        LearningLanguage.INDONESIAN -> id
        LearningLanguage.ENGLISH -> en
    }
}

/** Isi gambar pada kartu belajar. Cara menggambarnya ditentukan oleh layer UI. */
sealed interface LessonVisual {
    data class Picture(val picture: PictureId) : LessonVisual

    /** [example] adalah gambar benda yang berawalan huruf ini, per bahasa. */
    data class Letter(val letter: Char, val example: LetterExample?) : LessonVisual

    /** Lambang angka, misalnya "7". */
    data class Number(val value: Int) : LessonVisual

    /** Sejumlah benda yang sama untuk dihitung. */
    data class Count(val value: Int, val picture: PictureId = PictureId.STAR) : LessonVisual

    /** Bayangan gelap dari sebuah gambar. */
    data class Silhouette(val picture: PictureId) : LessonVisual

    /** Beberapa gambar yang mewakili satu kelompok. */
    data class Group(val pictures: List<PictureId>) : LessonVisual

    /** Pola yang harus dilanjutkan: [shown] diikuti satu kotak tanda tanya. */
    data class Sequence(val shown: List<PictureId>) : LessonVisual

    data class ColorBlob(val argb: Long) : LessonVisual
}

data class LetterExample(val id: PictureId?, val en: PictureId?) {

    operator fun get(language: LearningLanguage): PictureId? = when (language) {
        LearningLanguage.INDONESIAN -> id
        LearningLanguage.ENGLISH -> en
    }
}

/**
 * Satu kartu belajar sekaligus satu bahan soal.
 *
 * [speech] dibacakan saat kartu tampil dan [prompt] dibacakan sebagai pertanyaan kuis.
 * [optionVisual] adalah tampilannya sebagai pilihan jawaban, [promptVisual] gambar di atas soal.
 */
data class LessonItem(
    val id: String,
    val visual: LessonVisual,
    val title: LocalizedText,
    val speech: LocalizedText,
    val prompt: LocalizedText,
    val caption: LocalizedText? = null,
    val optionVisual: LessonVisual = visual,
    val promptVisual: LessonVisual? = null,
)

/** [isBilingual]: setiap kata diucapkan dalam dua bahasa, dan kuisnya memakai bahasa yang baru. */
data class Lesson(
    val topic: CatalogId,
    val items: List<LessonItem>,
    val isBilingual: Boolean = false,
)

/** [lastIndex] adalah kartu terakhir yang dibuka, supaya anak bisa melanjutkan dari situ. */
data class LessonProgress(
    val topic: CatalogId,
    val lastIndex: Int,
    val seenCount: Int,
    val completions: Int,
    val updatedAt: Long = 0,
) {
    fun fraction(totalItems: Int): Float = when {
        completions > 0 -> 1f
        totalItems == 0 -> 0f
        else -> (seenCount.toFloat() / totalItems).coerceIn(0f, 1f)
    }
}

/** Kalimat penyemangat. Tidak ada kalimat yang menyalahkan anak. */
object LessonPhrases {
    val praises = listOf(
        LocalizedText("Hebat!", "Great!"),
        LocalizedText("Pintar!", "Well done!"),
        LocalizedText("Bagus sekali!", "Wonderful!"),
        LocalizedText("Betul!", "That is right!"),
    )
    val tryAgain = LocalizedText("Coba lagi, ya!", "Try again!")
    val finished = LocalizedText("Hore! Kamu hebat!", "Hooray! You did it!")
}
