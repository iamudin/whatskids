package com.whatskids.tv.data.local.content

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LocalizedText
import com.whatskids.tv.domain.model.PictureId
import com.whatskids.tv.domain.model.Sprite
import com.whatskids.tv.domain.model.Story
import com.whatskids.tv.domain.model.StoryBackground
import com.whatskids.tv.domain.model.StoryPage

internal val calmStories: List<Story> = listOf(
    Story(
        CatalogId.STORY_MOON,
        listOf(
            StoryPage(
                StoryBackground.NIGHT,
                listOf(
                    Sprite(PictureId.MOON, x = 54f, y = 12f, size = 40f),
                ),
                LocalizedText(
                    "Bulan sudah bangun. Langit mulai gelap.",
                    "The moon is awake. The sky is getting dark.",
                ),
            ),
            StoryPage(
                StoryBackground.NIGHT,
                listOf(
                    Sprite(PictureId.MOON, x = 104f, y = 4f, size = 28f),
                    Sprite(PictureId.SHEEP, x = 50f, y = 42f, size = 44f),
                ),
                LocalizedText(
                    "Selamat tidur, Domba. Bulumu hangat sekali.",
                    "Good night, Sheep. Your wool is so warm.",
                ),
            ),
            StoryPage(
                StoryBackground.NIGHT,
                listOf(
                    Sprite(PictureId.MOON, x = 104f, y = 4f, size = 28f),
                    Sprite(PictureId.RABBIT, x = 50f, y = 40f, size = 44f),
                ),
                LocalizedText(
                    "Selamat tidur, Kelinci. Besok kita melompat lagi.",
                    "Good night, Rabbit. We will hop again tomorrow.",
                ),
            ),
            StoryPage(
                StoryBackground.NIGHT,
                listOf(
                    Sprite(PictureId.MOON, x = 104f, y = 4f, size = 28f),
                    Sprite(PictureId.TREE, x = 18f, y = 18f, size = 58f),
                    Sprite(PictureId.BIRD, x = 62f, y = 44f, size = 32f),
                ),
                LocalizedText(
                    "Selamat tidur, Burung. Istirahatkan sayapmu.",
                    "Good night, Bird. Rest your wings.",
                ),
            ),
            StoryPage(
                StoryBackground.NIGHT,
                listOf(
                    Sprite(PictureId.MOON, x = 104f, y = 4f, size = 28f),
                    Sprite(PictureId.HOUSE, x = 44f, y = 26f, size = 56f),
                ),
                LocalizedText(
                    "Rumah sudah tenang. Lampu sudah redup.",
                    "The house is quiet. The lights are low.",
                ),
            ),
            StoryPage(
                StoryBackground.NIGHT,
                listOf(
                    Sprite(PictureId.MOON, x = 50f, y = 8f, size = 44f),
                    Sprite(PictureId.SHEEP, x = 12f, y = 52f, size = 30f),
                    Sprite(PictureId.RABBIT, x = 56f, y = 54f, size = 30f),
                    Sprite(PictureId.BIRD, x = 100f, y = 54f, size = 28f),
                ),
                LocalizedText(
                    "Selamat tidur, anak baik. Mimpi indah, ya.",
                    "Good night, little one. Sweet dreams.",
                ),
            ),
        ),
    ),
    Story(
        CatalogId.STORY_CLEAN,
        listOf(
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.CAT, x = 36f, y = 38f, size = 46f),
                    Sprite(PictureId.BALL, x = 90f, y = 62f, size = 24f),
                ),
                LocalizedText(
                    "Kucing selesai bermain. Tangannya kotor.",
                    "Cat finished playing. His hands were dirty.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.CAT, x = 22f, y = 38f, size = 46f),
                    Sprite(PictureId.APPLE, x = 88f, y = 50f, size = 32f),
                ),
                LocalizedText(
                    "Perutnya lapar. Ada apel di meja!",
                    "He was hungry. There was an apple on the table!",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.CAT, x = 18f, y = 40f, size = 42f),
                    Sprite(PictureId.DOG, x = 78f, y = 38f, size = 46f),
                ),
                LocalizedText(
                    "\"Cuci tangan dulu, ya,\" kata Anjing.",
                    "\"Wash your hands first,\" said Dog.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.CAT, x = 26f, y = 40f, size = 44f),
                    Sprite(PictureId.HAND, x = 76f, y = 46f, size = 30f),
                    Sprite(PictureId.WATER_DROP, x = 100f, y = 30f, size = 28f),
                ),
                LocalizedText(
                    "Kucing menggosok tangannya dengan sabun. Gosok, gosok, gosok!",
                    "Cat rubbed his hands with soap. Scrub, scrub, scrub!",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.WATER_DROP, x = 30f, y = 14f, size = 30f),
                    Sprite(PictureId.WATER_DROP, x = 84f, y = 14f, size = 30f),
                    Sprite(PictureId.HAND, x = 54f, y = 46f, size = 40f),
                ),
                LocalizedText(
                    "Lalu tangannya dibilas air sampai bersih.",
                    "Then he rinsed them with water until they were clean.",
                ),
            ),
            StoryPage(
                StoryBackground.ROOM,
                listOf(
                    Sprite(PictureId.CAT, x = 26f, y = 38f, size = 46f),
                    Sprite(PictureId.APPLE, x = 78f, y = 48f, size = 30f),
                    Sprite(PictureId.STAR, x = 106f, y = 18f, size = 20f),
                ),
                LocalizedText(
                    "Sekarang Kucing bisa makan apel. Nyam, nyam!",
                    "Now Cat can eat his apple. Yum, yum!",
                ),
            ),
        ),
    ),
)
