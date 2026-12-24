package com.whatskids.tv.domain.model

/** Ukuran panggung cerita. Posisi dan ukuran [Sprite] memakai satuan ini. */
const val STAGE_WIDTH = 144f
const val STAGE_HEIGHT = 96f

enum class StoryBackground { MEADOW, FOREST, SEA, NIGHT, ROOM }

/** [x] dan [y] adalah sudut kiri atas gambar berbentuk persegi dengan sisi [size]. */
data class Sprite(val picture: PictureId, val x: Float, val y: Float, val size: Float)

data class StoryPage(
    val background: StoryBackground,
    val sprites: List<Sprite>,
    val text: LocalizedText,
)

data class Story(val id: CatalogId, val pages: List<StoryPage>)
