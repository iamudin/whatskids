package com.whatskids.tv.data.local.content

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LocalizedText
import com.whatskids.tv.domain.model.PictureId
import com.whatskids.tv.domain.model.Sprite
import com.whatskids.tv.domain.model.Story
import com.whatskids.tv.domain.model.StoryBackground
import com.whatskids.tv.domain.model.StoryPage

internal val adventureStories: List<Story> = listOf(
    Story(
        CatalogId.STORY_RABBIT,
        listOf(
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.SUN, x = 112f, y = 4f, size = 26f),
                    Sprite(PictureId.RABBIT, x = 22f, y = 38f, size = 40f),
                    Sprite(PictureId.CARROT, x = 82f, y = 46f, size = 36f),
                ),
                LocalizedText(
                    "Kelinci menemukan wortel yang sangat besar.",
                    "Rabbit found a very big carrot.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.SUN, x = 112f, y = 4f, size = 26f),
                    Sprite(PictureId.RABBIT, x = 38f, y = 38f, size = 40f),
                    Sprite(PictureId.CARROT, x = 66f, y = 36f, size = 48f),
                ),
                LocalizedText(
                    "Ia menarik wortel itu. Uh, berat sekali!",
                    "He pulled and pulled. Oh, so heavy!",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.TREE, x = 2f, y = 14f, size = 40f),
                    Sprite(PictureId.SHEEP, x = 34f, y = 42f, size = 36f),
                    Sprite(PictureId.DUCK, x = 102f, y = 48f, size = 32f),
                    Sprite(PictureId.RABBIT, x = 68f, y = 40f, size = 36f),
                ),
                LocalizedText(
                    "Domba dan Bebek datang membantu.",
                    "Sheep and Duck came to help.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.SHEEP, x = 4f, y = 42f, size = 34f),
                    Sprite(PictureId.RABBIT, x = 36f, y = 42f, size = 34f),
                    Sprite(PictureId.DUCK, x = 68f, y = 46f, size = 30f),
                    Sprite(PictureId.CARROT, x = 92f, y = 22f, size = 50f),
                ),
                LocalizedText(
                    "Satu, dua, tiga! Wortelnya tercabut!",
                    "One, two, three! Out came the carrot!",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.HOUSE, x = 8f, y = 24f, size = 46f),
                    Sprite(PictureId.RABBIT, x = 58f, y = 44f, size = 34f),
                    Sprite(PictureId.CARROT, x = 86f, y = 54f, size = 24f),
                    Sprite(PictureId.CARROT, x = 108f, y = 54f, size = 24f),
                ),
                LocalizedText(
                    "Kelinci membagi wortel itu untuk semua teman.",
                    "Rabbit shared the carrot with all his friends.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.SHEEP, x = 16f, y = 44f, size = 36f),
                    Sprite(PictureId.RABBIT, x = 54f, y = 44f, size = 36f),
                    Sprite(PictureId.DUCK, x = 94f, y = 48f, size = 32f),
                    Sprite(PictureId.HEART, x = 62f, y = 10f, size = 22f),
                ),
                LocalizedText(
                    "Makan bersama teman terasa lebih enak.",
                    "Food tastes better with friends.",
                ),
            ),
        ),
    ),
    Story(
        CatalogId.STORY_DUCK,
        listOf(
            StoryPage(
                StoryBackground.FOREST,
                listOf(
                    Sprite(PictureId.DUCK, x = 58f, y = 50f, size = 34f),
                ),
                LocalizedText(
                    "Bebek Kecil berjalan terlalu jauh dari rumah.",
                    "Little Duck walked too far from home.",
                ),
            ),
            StoryPage(
                StoryBackground.FOREST,
                listOf(
                    Sprite(PictureId.TREE, x = 50f, y = 2f, size = 60f),
                    Sprite(PictureId.DUCK, x = 62f, y = 58f, size = 28f),
                ),
                LocalizedText(
                    "Ia tidak tahu jalan pulang. Bebek Kecil merasa sedih.",
                    "He did not know the way back. Little Duck felt sad.",
                ),
            ),
            StoryPage(
                StoryBackground.FOREST,
                listOf(
                    Sprite(PictureId.ELEPHANT, x = 72f, y = 24f, size = 58f),
                    Sprite(PictureId.DUCK, x = 30f, y = 54f, size = 30f),
                ),
                LocalizedText(
                    "Gajah, tetangganya, datang. \"Jangan takut, aku antar pulang,\" katanya.",
                    "Elephant, his neighbour, came by. \"Do not be afraid, I will take you home,\" she said.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.SUN, x = 110f, y = 4f, size = 26f),
                    Sprite(PictureId.ELEPHANT, x = 58f, y = 24f, size = 56f),
                    Sprite(PictureId.DUCK, x = 24f, y = 54f, size = 30f),
                ),
                LocalizedText(
                    "Mereka berjalan bersama melewati padang rumput.",
                    "They walked together across the meadow.",
                ),
            ),
            StoryPage(
                StoryBackground.SEA,
                listOf(
                    Sprite(PictureId.SUN, x = 10f, y = 4f, size = 26f),
                    Sprite(PictureId.DUCK, x = 62f, y = 26f, size = 38f),
                ),
                LocalizedText(
                    "Lihat! Itu danau tempat tinggal Bebek Kecil!",
                    "Look! There is the lake where Little Duck lives!",
                ),
            ),
            StoryPage(
                StoryBackground.SEA,
                listOf(
                    Sprite(PictureId.DUCK, x = 26f, y = 30f, size = 36f),
                    Sprite(PictureId.DUCK, x = 62f, y = 30f, size = 30f),
                    Sprite(PictureId.HEART, x = 66f, y = 4f, size = 20f),
                    Sprite(PictureId.ELEPHANT, x = 94f, y = 20f, size = 46f),
                ),
                LocalizedText(
                    "\"Terima kasih, Gajah!\" kata Bebek Kecil dengan gembira.",
                    "\"Thank you, Elephant!\" said Little Duck happily.",
                ),
            ),
        ),
    ),
    Story(
        CatalogId.STORY_BIRD,
        listOf(
            StoryPage(
                StoryBackground.FOREST,
                listOf(
                    Sprite(PictureId.TREE, x = 44f, y = 0f, size = 66f),
                    Sprite(PictureId.BIRD, x = 60f, y = 2f, size = 30f),
                ),
                LocalizedText(
                    "Burung Kecil ingin bisa terbang.",
                    "Little Bird wanted to fly.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.TREE, x = 4f, y = 6f, size = 60f),
                    Sprite(PictureId.BIRD, x = 72f, y = 58f, size = 30f),
                ),
                LocalizedText(
                    "Ia mengepakkan sayap, lalu mendarat di rumput yang empuk.",
                    "She flapped her wings and landed on the soft grass.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.RABBIT, x = 22f, y = 42f, size = 38f),
                    Sprite(PictureId.BIRD, x = 74f, y = 50f, size = 32f),
                ),
                LocalizedText(
                    "\"Tidak apa-apa. Coba lagi, yuk!\" kata Kelinci.",
                    "\"That is okay. Let us try again!\" said Rabbit.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.BIRD, x = 20f, y = 54f, size = 26f),
                    Sprite(PictureId.BIRD, x = 56f, y = 38f, size = 28f),
                    Sprite(PictureId.BIRD, x = 94f, y = 22f, size = 30f),
                ),
                LocalizedText(
                    "Burung Kecil mencoba lagi, dan lagi, dan lagi.",
                    "Little Bird tried again, and again, and again.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.SUN, x = 10f, y = 6f, size = 32f),
                    Sprite(PictureId.BIRD, x = 70f, y = 6f, size = 46f),
                    Sprite(PictureId.RABBIT, x = 56f, y = 58f, size = 30f),
                ),
                LocalizedText(
                    "Hore! Burung Kecil terbang tinggi!",
                    "Hooray! Little Bird flew up high!",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.BIRD, x = 38f, y = 20f, size = 38f),
                    Sprite(PictureId.RABBIT, x = 78f, y = 44f, size = 38f),
                    Sprite(PictureId.STAR, x = 18f, y = 10f, size = 20f),
                    Sprite(PictureId.STAR, x = 114f, y = 14f, size = 20f),
                ),
                LocalizedText(
                    "Kalau belum bisa, kita coba lagi, ya!",
                    "If we cannot do it yet, we try again!",
                ),
            ),
        ),
    ),
    Story(
        CatalogId.STORY_FRIEND,
        listOf(
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.TREE, x = 98f, y = 10f, size = 46f),
                    Sprite(PictureId.PANDA, x = 30f, y = 40f, size = 40f),
                    Sprite(PictureId.BALL, x = 74f, y = 60f, size = 24f),
                ),
                LocalizedText(
                    "Panda bermain bola sendirian.",
                    "Panda was playing ball all alone.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.HOUSE, x = 88f, y = 18f, size = 46f),
                    Sprite(PictureId.FOX, x = 72f, y = 50f, size = 34f),
                    Sprite(PictureId.PANDA, x = 14f, y = 46f, size = 34f),
                ),
                LocalizedText(
                    "Rubah baru saja pindah. Ia malu untuk menyapa.",
                    "Fox had just moved in. He was too shy to say hello.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.PANDA, x = 26f, y = 40f, size = 42f),
                    Sprite(PictureId.FOX, x = 78f, y = 40f, size = 42f),
                ),
                LocalizedText(
                    "\"Halo! Mau main bersamaku?\" tanya Panda.",
                    "\"Hello! Do you want to play with me?\" asked Panda.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.SUN, x = 112f, y = 4f, size = 26f),
                    Sprite(PictureId.PANDA, x = 14f, y = 42f, size = 38f),
                    Sprite(PictureId.BALL, x = 60f, y = 22f, size = 26f),
                    Sprite(PictureId.FOX, x = 92f, y = 42f, size = 38f),
                ),
                LocalizedText(
                    "Mereka bermain bola sambil tertawa.",
                    "They played ball and laughed.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.PANDA, x = 18f, y = 42f, size = 38f),
                    Sprite(PictureId.ICE_CREAM, x = 58f, y = 44f, size = 26f),
                    Sprite(PictureId.ICE_CREAM, x = 76f, y = 44f, size = 26f),
                    Sprite(PictureId.FOX, x = 98f, y = 42f, size = 38f),
                ),
                LocalizedText(
                    "Rubah berbagi es krim dengan Panda.",
                    "Fox shared his ice cream with Panda.",
                ),
            ),
            StoryPage(
                StoryBackground.MEADOW,
                listOf(
                    Sprite(PictureId.PANDA, x = 28f, y = 42f, size = 40f),
                    Sprite(PictureId.FOX, x = 76f, y = 42f, size = 40f),
                    Sprite(PictureId.HEART, x = 60f, y = 10f, size = 24f),
                ),
                LocalizedText(
                    "Sekarang mereka berteman baik.",
                    "Now they are good friends.",
                ),
            ),
        ),
    ),
)
