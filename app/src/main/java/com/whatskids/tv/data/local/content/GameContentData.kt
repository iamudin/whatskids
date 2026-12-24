package com.whatskids.tv.data.local.content

import com.whatskids.tv.domain.model.ColoredThing
import com.whatskids.tv.domain.model.GameContent
import com.whatskids.tv.domain.model.LocalizedText
import com.whatskids.tv.domain.model.PickQuestion
import com.whatskids.tv.domain.model.PictureId
import com.whatskids.tv.domain.model.SortGroup

private const val RED = 0xFFF2443D
private const val YELLOW = 0xFFFFD02E
private const val BLUE = 0xFF2F7BE8
private const val GREEN = 0xFF2FAE5B
private const val ORANGE = 0xFFFF8A1F
private const val PURPLE = 0xFF8B4FD9

private val fruits = listOf(PictureId.APPLE, PictureId.ORANGE, PictureId.GRAPES, PictureId.PINEAPPLE)
private val vehicles = listOf(
    PictureId.CAR, PictureId.BUS, PictureId.TRAIN, PictureId.TRUCK,
    PictureId.PLANE, PictureId.SHIP, PictureId.BICYCLE, PictureId.MOTORCYCLE,
)
private val animals = listOf(
    PictureId.CAT, PictureId.COW, PictureId.DUCK, PictureId.RABBIT,
    PictureId.ELEPHANT, PictureId.LION, PictureId.FISH, PictureId.BIRD,
)
private val householdThings = listOf(
    PictureId.CHAIR, PictureId.LAMP, PictureId.CUP, PictureId.SPOON,
    PictureId.BOOK, PictureId.KEY, PictureId.UMBRELLA, PictureId.VASE,
)
private val bodyParts = listOf(
    PictureId.EYE, PictureId.NOSE, PictureId.HAND, PictureId.FOOT,
    PictureId.EAR, PictureId.MOUTH, PictureId.TOOTH, PictureId.HAIR,
)

internal val gameContent = GameContent(
    // Hanya gambar yang bayangannya mudah dibedakan.
    silhouettes = listOf(
        PictureId.ELEPHANT, PictureId.FISH, PictureId.SNAKE, PictureId.DUCK, PictureId.RABBIT,
        PictureId.CAR, PictureId.PLANE, PictureId.SHIP, PictureId.BICYCLE, PictureId.UMBRELLA,
        PictureId.KEY, PictureId.HOUSE, PictureId.HAND, PictureId.ICE_CREAM, PictureId.CARROT,
        PictureId.PINEAPPLE, PictureId.CHAIR, PictureId.HAT,
    ),
    coloredThings = listOf(
        ColoredThing(PictureId.APPLE, RED),
        ColoredThing(PictureId.UMBRELLA, RED),
        ColoredThing(PictureId.DUCK, YELLOW),
        ColoredThing(PictureId.BUS, YELLOW),
        ColoredThing(PictureId.BIRD, BLUE),
        ColoredThing(PictureId.HAT, BLUE),
        ColoredThing(PictureId.FROG, GREEN),
        ColoredThing(PictureId.SNAKE, GREEN),
        ColoredThing(PictureId.ORANGE, ORANGE),
        ColoredThing(PictureId.CARROT, ORANGE),
        ColoredThing(PictureId.GRAPES, PURPLE),
    ),
    shapes = listOf(
        PictureId.CIRCLE, PictureId.SQUARE, PictureId.TRIANGLE, PictureId.RECTANGLE,
        PictureId.OVAL, PictureId.DIAMOND, PictureId.STAR, PictureId.HEART,
    ),
    countables = listOf(
        PictureId.APPLE, PictureId.BALL, PictureId.DUCK, PictureId.FISH, PictureId.CAR, PictureId.ICE_CREAM,
    ),
    pickQuestions = listOf(
        PickQuestion(
            LocalizedText("Mana yang bisa terbang?", "Which one can fly?"),
            matches = listOf(PictureId.PLANE, PictureId.BIRD),
            others = listOf(PictureId.CAR, PictureId.HOUSE, PictureId.COW, PictureId.FISH),
        ),
        PickQuestion(
            LocalizedText("Mana yang hidup di dalam air?", "Which one lives in the water?"),
            matches = listOf(PictureId.FISH),
            others = listOf(PictureId.CAT, PictureId.LION, PictureId.BIRD, PictureId.CAR),
        ),
        PickQuestion(
            LocalizedText("Mana yang bisa dimakan?", "Which one can we eat?"),
            matches = fruits + PictureId.CARROT,
            others = listOf(PictureId.SHOE, PictureId.KEY, PictureId.BALL, PictureId.LAMP),
        ),
        PickQuestion(
            LocalizedText("Mana yang punya roda?", "Which one has wheels?"),
            matches = listOf(PictureId.CAR, PictureId.BUS, PictureId.BICYCLE),
            others = listOf(PictureId.SHIP, PictureId.HOUSE, PictureId.RABBIT, PictureId.CUP),
        ),
        PickQuestion(
            LocalizedText("Mana yang dipakai di kepala?", "Which one do we wear on our head?"),
            matches = listOf(PictureId.HAT),
            others = listOf(PictureId.SHOE, PictureId.SPOON, PictureId.BOOK, PictureId.CUP),
        ),
        PickQuestion(
            LocalizedText("Mana yang dipakai di kaki?", "Which one do we wear on our feet?"),
            matches = listOf(PictureId.SHOE),
            others = listOf(PictureId.HAT, PictureId.UMBRELLA, PictureId.KEY, PictureId.LAMP),
        ),
        PickQuestion(
            LocalizedText("Mana yang dipakai saat hujan?", "Which one do we use in the rain?"),
            matches = listOf(PictureId.UMBRELLA),
            others = listOf(PictureId.SPOON, PictureId.CHAIR, PictureId.BALL, PictureId.LAMP),
        ),
        PickQuestion(
            LocalizedText("Mana yang bisa kita baca?", "Which one can we read?"),
            matches = listOf(PictureId.BOOK),
            others = listOf(PictureId.SHOE, PictureId.APPLE, PictureId.BICYCLE, PictureId.CUP),
        ),
        PickQuestion(
            LocalizedText("Mana yang ada di langit malam?", "Which one is in the night sky?"),
            matches = listOf(PictureId.MOON),
            others = listOf(PictureId.CHAIR, PictureId.TRUCK, PictureId.CARROT, PictureId.DOG),
        ),
    ),
    // Tiga gambar pertama menjadi contoh di keranjang, sisanya menjadi soal.
    sortGroups = listOf(
        SortGroup("animals", animals),
        SortGroup("vehicles", vehicles),
        SortGroup("things", householdThings),
        SortGroup("body", bodyParts),
    ),
)
