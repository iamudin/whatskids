package com.whatskids.tv.domain.model

data class ColoredThing(val picture: PictureId, val argb: Long)

/** Pertanyaan dengan gambar yang tepat dan gambar yang jelas-jelas bukan jawabannya. */
data class PickQuestion(
    val prompt: LocalizedText,
    val matches: List<PictureId>,
    val others: List<PictureId>,
)

data class SortGroup(val id: String, val pictures: List<PictureId>)

/** Bahan mentah semua mini games. [GameBuilder] yang mengacaknya menjadi soal. */
data class GameContent(
    val silhouettes: List<PictureId>,
    val coloredThings: List<ColoredThing>,
    val shapes: List<PictureId>,
    val countables: List<PictureId>,
    val pickQuestions: List<PickQuestion>,
    val sortGroups: List<SortGroup>,
)

enum class PuzzleScene { FARM, SEA, SKY, NIGHT }

data class PuzzleBoard(val scene: PuzzleScene, val columns: Int, val rows: Int, val tray: List<Int>) {
    val pieceCount: Int get() = columns * rows
}
