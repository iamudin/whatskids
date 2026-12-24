package com.whatskids.tv.data.local.content

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.Lesson
import com.whatskids.tv.domain.model.LessonItem
import com.whatskids.tv.domain.model.LessonVisual
import com.whatskids.tv.domain.model.LetterExample
import com.whatskids.tv.domain.model.LocalizedText
import com.whatskids.tv.domain.model.PictureId

private class LetterWord(val word: String, val picture: PictureId)

/** Huruf Q sengaja tanpa contoh: tidak ada kata berawalan Q yang akrab bagi balita. */
internal fun letterLesson() = Lesson(CatalogId.LETTERS, letters)

private val letters = listOf(
    letter('A', LetterWord("Apel", PictureId.APPLE), LetterWord("Apple", PictureId.APPLE)),
    letter('B', LetterWord("Bola", PictureId.BALL), LetterWord("Ball", PictureId.BALL)),
    letter('C', LetterWord("Cangkir", PictureId.CUP), LetterWord("Cat", PictureId.CAT)),
    letter('D', LetterWord("Domba", PictureId.SHEEP), LetterWord("Duck", PictureId.DUCK)),
    letter('E', LetterWord("Es krim", PictureId.ICE_CREAM), LetterWord("Elephant", PictureId.ELEPHANT)),
    letter('F', LetterWord("Foto", PictureId.PHOTO), LetterWord("Fish", PictureId.FISH)),
    letter('G', LetterWord("Gajah", PictureId.ELEPHANT), LetterWord("Grapes", PictureId.GRAPES)),
    letter('H', LetterWord("Hati", PictureId.HEART), LetterWord("House", PictureId.HOUSE)),
    letter('I', LetterWord("Ikan", PictureId.FISH), LetterWord("Ice cream", PictureId.ICE_CREAM)),
    letter('J', LetterWord("Jeruk", PictureId.ORANGE), LetterWord("Juice", PictureId.JUICE)),
    letter('K', LetterWord("Kucing", PictureId.CAT), LetterWord("Key", PictureId.KEY)),
    letter('L', LetterWord("Lampu", PictureId.LAMP), LetterWord("Lamp", PictureId.LAMP)),
    letter('M', LetterWord("Mobil", PictureId.CAR), LetterWord("Moon", PictureId.MOON)),
    letter('N', LetterWord("Nanas", PictureId.PINEAPPLE), LetterWord("Nose", PictureId.NOSE)),
    letter('O', LetterWord("Ombak", PictureId.WAVE), LetterWord("Orange", PictureId.ORANGE)),
    letter('P', LetterWord("Payung", PictureId.UMBRELLA), LetterWord("Panda", PictureId.PANDA)),
    letter('Q'),
    letter('R', LetterWord("Rumah", PictureId.HOUSE), LetterWord("Rabbit", PictureId.RABBIT)),
    letter('S', LetterWord("Sapi", PictureId.COW), LetterWord("Snake", PictureId.SNAKE)),
    letter('T', LetterWord("Topi", PictureId.HAT), LetterWord("Train", PictureId.TRAIN)),
    letter('U', LetterWord("Ular", PictureId.SNAKE), LetterWord("Umbrella", PictureId.UMBRELLA)),
    letter('V', LetterWord("Vas", PictureId.VASE), LetterWord("Vase", PictureId.VASE)),
    letter('W', LetterWord("Wortel", PictureId.CARROT), LetterWord("Wave", PictureId.WAVE)),
    letter('X', LetterWord("Xilofon", PictureId.XYLOPHONE), LetterWord("Xylophone", PictureId.XYLOPHONE)),
    letter('Y', LetterWord("Yoyo", PictureId.YOYO), LetterWord("Yo-yo", PictureId.YOYO)),
    letter('Z', LetterWord("Zebra", PictureId.ZEBRA), LetterWord("Zebra", PictureId.ZEBRA)),
)

private fun letter(letter: Char, indonesian: LetterWord? = null, english: LetterWord? = null) = LessonItem(
    id = letter.lowercase(),
    visual = LessonVisual.Letter(letter, LetterExample(indonesian?.picture, english?.picture)),
    title = LocalizedText(indonesian?.word ?: "Huruf $letter", english?.word ?: "Letter $letter"),
    speech = LocalizedText(
        id = if (indonesian == null) "Huruf $letter." else "$letter. ${indonesian.word}.",
        en = if (english == null) "Letter $letter." else "$letter. ${english.word}.",
    ),
    prompt = LocalizedText("Mana huruf $letter?", "Where is the letter $letter?"),
    optionVisual = LessonVisual.Letter(letter, example = null),
)
