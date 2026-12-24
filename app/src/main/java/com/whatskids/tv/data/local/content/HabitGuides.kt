package com.whatskids.tv.data.local.content

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LocalizedText
import com.whatskids.tv.domain.model.PictureId
import com.whatskids.tv.domain.model.Sprite
import com.whatskids.tv.domain.model.Story
import com.whatskids.tv.domain.model.StoryBackground
import com.whatskids.tv.domain.model.StoryPage

/** Panduan langkah demi langkah, dibaca dengan layar yang sama seperti cerita. */
internal val habitGuides: List<Story> = listOf(
    Story(
        CatalogId.TIDY_TOYS,
        listOf(
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.BALL, x = 14f, y = 58f, size = 24f),
                    Sprite(PictureId.CAR, x = 50f, y = 58f, size = 28f),
                    Sprite(PictureId.YOYO, x = 92f, y = 60f, size = 22f),
                ),
                LocalizedText(
                    "Selesai bermain, mainan masih berserakan.",
                    "Play time is over and the toys are everywhere.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.TOY_BOX, x = 74f, y = 34f, size = 52f),
                    Sprite(PictureId.BALL, x = 22f, y = 52f, size = 30f),
                ),
                LocalizedText(
                    "Ambil satu mainan, masukkan ke kotak.",
                    "Pick up one toy and put it in the box.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.TOY_BOX, x = 74f, y = 34f, size = 52f),
                    Sprite(PictureId.CAR, x = 14f, y = 54f, size = 28f),
                    Sprite(PictureId.YOYO, x = 46f, y = 56f, size = 24f),
                ),
                LocalizedText(
                    "Satu lagi, dan satu lagi. Sampai habis!",
                    "One more, and one more. Until they are all gone!",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.TOY_BOX, x = 46f, y = 34f, size = 54f),
                    Sprite(PictureId.STAR, x = 16f, y = 20f, size = 24f),
                    Sprite(PictureId.STAR, x = 106f, y = 40f, size = 22f),
                ),
                LocalizedText(
                    "Rapi! Besok mainannya mudah dicari.",
                    "All tidy! Tomorrow the toys are easy to find.",
                ),
            ),
        ),
    ),
    Story(
        CatalogId.BRUSH_TEETH,
        listOf(
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.TOOTHBRUSH, x = 20f, y = 34f, size = 46f),
                    Sprite(PictureId.CUP, x = 82f, y = 48f, size = 36f),
                ),
                LocalizedText(
                    "Siapkan sikat gigi, pasta gigi, dan air.",
                    "Get your toothbrush, toothpaste, and water.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.TOOTH, x = 30f, y = 30f, size = 50f),
                    Sprite(PictureId.TOOTHBRUSH, x = 78f, y = 30f, size = 46f),
                ),
                LocalizedText(
                    "Sikat gigi depan, naik dan turun.",
                    "Brush your front teeth, up and down.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.MOUTH, x = 24f, y = 36f, size = 48f),
                    Sprite(PictureId.TOOTHBRUSH, x = 76f, y = 30f, size = 46f),
                ),
                LocalizedText(
                    "Sikat juga gigi belakang. Pelan-pelan, ya.",
                    "Brush the back teeth too. Nice and gently.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.CUP, x = 22f, y = 44f, size = 38f),
                    Sprite(PictureId.WATER_DROP, x = 84f, y = 30f, size = 36f),
                ),
                LocalizedText(
                    "Kumur dengan air, lalu buang.",
                    "Rinse with water, then spit it out.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.TOOTH, x = 46f, y = 28f, size = 52f),
                    Sprite(PictureId.STAR, x = 16f, y = 16f, size = 24f),
                    Sprite(PictureId.STAR, x = 106f, y = 40f, size = 22f),
                ),
                LocalizedText(
                    "Gigi bersih dan kuat! Sikat pagi dan malam, ya.",
                    "Clean, strong teeth! Brush in the morning and at night.",
                ),
            ),
        ),
    ),
    Story(
        CatalogId.WASH_HANDS,
        listOf(
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.WATER_DROP, x = 32f, y = 10f, size = 34f),
                    Sprite(PictureId.HAND, x = 68f, y = 40f, size = 46f),
                ),
                LocalizedText(
                    "Basahi tanganmu dengan air.",
                    "Wet your hands with water.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.SOAP, x = 20f, y = 44f, size = 40f),
                    Sprite(PictureId.HAND, x = 76f, y = 40f, size = 46f),
                ),
                LocalizedText(
                    "Ambil sabun secukupnya.",
                    "Take a little soap.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.HAND, x = 24f, y = 38f, size = 46f),
                    Sprite(PictureId.HAND, x = 74f, y = 38f, size = 46f),
                    Sprite(PictureId.SOAP, x = 56f, y = 6f, size = 30f),
                ),
                LocalizedText(
                    "Gosok telapak, punggung tangan, dan sela jari.",
                    "Rub your palms, the backs, and between your fingers.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.WATER_DROP, x = 20f, y = 10f, size = 28f),
                    Sprite(PictureId.WATER_DROP, x = 96f, y = 10f, size = 28f),
                    Sprite(PictureId.HAND, x = 50f, y = 42f, size = 46f),
                ),
                LocalizedText(
                    "Bilas sampai sabunnya hilang, lalu keringkan.",
                    "Rinse until the soap is gone, then dry your hands.",
                ),
            ),
        ),
    ),
    Story(
        CatalogId.MAKE_BED,
        listOf(
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.BED, x = 38f, y = 22f, size = 70f),
                ),
                LocalizedText(
                    "Selamat pagi! Tempat tidurmu masih berantakan.",
                    "Good morning! Your bed is still messy.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.BED, x = 20f, y = 24f, size = 66f),
                    Sprite(PictureId.HAND, x = 98f, y = 44f, size = 34f),
                ),
                LocalizedText(
                    "Taruh bantal di tempatnya.",
                    "Put the pillow in its place.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.HAND, x = 10f, y = 46f, size = 32f),
                    Sprite(PictureId.BED, x = 44f, y = 22f, size = 70f),
                ),
                LocalizedText(
                    "Tarik selimutnya sampai rapi.",
                    "Pull the blanket until it is neat.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.BED, x = 34f, y = 24f, size = 66f),
                    Sprite(PictureId.STAR, x = 12f, y = 14f, size = 24f),
                    Sprite(PictureId.STAR, x = 112f, y = 46f, size = 22f),
                ),
                LocalizedText(
                    "Selesai! Kamarmu jadi nyaman.",
                    "Done! Now your room feels cosy.",
                ),
            ),
        ),
    ),
    Story(
        CatalogId.SHARE,
        listOf(
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.RABBIT, x = 14f, y = 44f, size = 38f),
                    Sprite(PictureId.BALL, x = 58f, y = 56f, size = 28f),
                ),
                LocalizedText(
                    "Kelinci punya bola baru.",
                    "Rabbit has a new ball.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.RABBIT, x = 14f, y = 44f, size = 38f),
                    Sprite(PictureId.BALL, x = 58f, y = 56f, size = 26f),
                    Sprite(PictureId.CAT, x = 94f, y = 46f, size = 38f),
                ),
                LocalizedText(
                    "Kucing juga ingin bermain.",
                    "Cat would like to play too.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.RABBIT, x = 14f, y = 42f, size = 40f),
                    Sprite(PictureId.GIFT, x = 56f, y = 34f, size = 32f),
                    Sprite(PictureId.CAT, x = 92f, y = 42f, size = 40f),
                ),
                LocalizedText(
                    "\"Ini, kita main bergantian,\" kata Kelinci.",
                    "\"Here, let us take turns,\" says Rabbit.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.RABBIT, x = 22f, y = 42f, size = 40f),
                    Sprite(PictureId.CAT, x = 82f, y = 42f, size = 40f),
                    Sprite(PictureId.HEART, x = 60f, y = 12f, size = 24f),
                ),
                LocalizedText(
                    "Berbagi membuat semua orang senang.",
                    "Sharing makes everyone happy.",
                ),
            ),
        ),
    ),
    Story(
        CatalogId.THANK_YOU,
        listOf(
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.SHEEP, x = 16f, y = 42f, size = 40f),
                    Sprite(PictureId.APPLE, x = 86f, y = 54f, size = 28f),
                ),
                LocalizedText(
                    "Domba memberimu sebuah apel.",
                    "Sheep gives you an apple.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.POLITE_WORDS, x = 44f, y = 16f, size = 54f),
                ),
                LocalizedText(
                    "Kalau diberi sesuatu, kita bilang \"Terima kasih!\"",
                    "When someone gives us something, we say \"Thank you!\"",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.SHEEP, x = 46f, y = 38f, size = 48f),
                    Sprite(PictureId.HEART, x = 92f, y = 18f, size = 24f),
                ),
                LocalizedText(
                    "Domba tersenyum dan menjawab, \"Sama-sama!\"",
                    "Sheep smiles and says, \"You are welcome!\"",
                ),
            ),
        ),
    ),
    Story(
        CatalogId.POLITE_WORDS,
        listOf(
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.CAT, x = 18f, y = 38f, size = 46f),
                    Sprite(PictureId.BOOK, x = 84f, y = 42f, size = 36f),
                ),
                LocalizedText(
                    "Mau meminta bantuan? Bilang \"Tolong\".",
                    "Do you need help? Say \"Please\".",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.DOG, x = 18f, y = 38f, size = 46f),
                    Sprite(PictureId.POLITE_WORDS, x = 80f, y = 24f, size = 44f),
                ),
                LocalizedText(
                    "\"Tolong ambilkan bukunya, ya.\"",
                    "\"Could you pass me the book, please?\"",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.CAT, x = 18f, y = 40f, size = 44f),
                    Sprite(PictureId.DOG, x = 82f, y = 40f, size = 44f),
                ),
                LocalizedText(
                    "Tidak sengaja menyenggol teman? Bilang \"Maaf\".",
                    "Did you bump into a friend? Say \"Sorry\".",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.CAT, x = 24f, y = 40f, size = 44f),
                    Sprite(PictureId.DOG, x = 76f, y = 40f, size = 44f),
                    Sprite(PictureId.HEART, x = 60f, y = 12f, size = 24f),
                ),
                LocalizedText(
                    "Tolong dan maaf adalah kata ajaib!",
                    "Please and sorry are magic words!",
                ),
            ),
        ),
    ),
    Story(
        CatalogId.ROUTINE,
        listOf(
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.SUN, x = 52f, y = 10f, size = 46f),
                    Sprite(PictureId.HOUSE, x = 10f, y = 44f, size = 42f),
                ),
                LocalizedText(
                    "Pagi: bangun, rapikan tempat tidur, lalu mandi.",
                    "Morning: wake up, make your bed, then have a wash.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.APPLE, x = 24f, y = 42f, size = 38f),
                    Sprite(PictureId.TOOTHBRUSH, x = 80f, y = 36f, size = 42f),
                ),
                LocalizedText(
                    "Sarapan dulu, lalu gosok gigi.",
                    "Have breakfast, then brush your teeth.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.TOY_BOX, x = 20f, y = 36f, size = 46f),
                    Sprite(PictureId.TOOTHBRUSH, x = 84f, y = 36f, size = 42f),
                ),
                LocalizedText(
                    "Malam: rapikan mainan, lalu gosok gigi lagi.",
                    "Evening: tidy the toys, then brush your teeth again.",
                ),
            ),
            StoryPage(
                StoryBackground.NIGHT,
                listOf(
                    Sprite(PictureId.MOON, x = 98f, y = 6f, size = 34f),
                    Sprite(PictureId.BED, x = 34f, y = 26f, size = 66f),
                ),
                LocalizedText(
                    "Dengarkan cerita, lalu tidur. Selamat malam!",
                    "Have a bedtime story, then sleep. Good night!",
                ),
            ),
        ),
    ),
)
