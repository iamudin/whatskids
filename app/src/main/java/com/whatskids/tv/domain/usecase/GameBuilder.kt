package com.whatskids.tv.domain.usecase

import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.ChoiceOption
import com.whatskids.tv.domain.model.ChoiceRound
import com.whatskids.tv.domain.model.GameContent
import com.whatskids.tv.domain.model.Lesson
import com.whatskids.tv.domain.model.LessonVisual
import com.whatskids.tv.domain.model.LocalizedText
import com.whatskids.tv.domain.model.PictureId
import com.whatskids.tv.domain.model.PuzzleBoard
import com.whatskids.tv.domain.model.PuzzleScene
import kotlin.random.Random

/** Enam gambar: lima terlihat dan satu ditebak. */
private const val PATTERN_LENGTH = 6

/** Menyusun soal acak untuk setiap mini game, dengan tingkat kesulitan sesuai usia. */
class GameBuilder(
    private val content: GameContent,
    private val animalSounds: Lesson,
    private val random: Random = Random.Default,
) {

    private class Difficulty(val rounds: Int, val options: Int, val maxCount: Int)

    /** Kosong bila [game] bukan permainan pilihan bergambar. */
    fun choiceRounds(game: CatalogId, ageGroup: AgeGroup): List<ChoiceRound> {
        val difficulty = when (ageGroup) {
            AgeGroup.TWO_TO_THREE -> Difficulty(rounds = 4, options = 2, maxCount = 5)
            AgeGroup.FOUR_TO_FIVE -> Difficulty(rounds = 6, options = 3, maxCount = 10)
        }
        return when (game) {
            CatalogId.GUESS_PICTURE -> silhouettes(difficulty)
            CatalogId.GUESS_SOUND -> sounds(difficulty)
            CatalogId.MATCH_COLOR -> colors(difficulty)
            CatalogId.MATCH_SHAPE -> shapes(difficulty)
            CatalogId.COUNT_OBJECTS -> counting(difficulty)
            CatalogId.SORT_OBJECTS -> sorting(difficulty)
            CatalogId.PICK_PICTURE -> picking(difficulty)
            CatalogId.PATTERN -> patterns(difficulty)
            else -> emptyList()
        }
    }

    /** Potongan di [PuzzleBoard.tray] sudah diacak dan tidak pernah langsung berurutan. */
    fun puzzle(ageGroup: AgeGroup): PuzzleBoard {
        val (columns, rows) = when (ageGroup) {
            AgeGroup.TWO_TO_THREE -> 2 to 2
            AgeGroup.FOUR_TO_FIVE -> 3 to 2
        }
        val ordered = (0 until columns * rows).toList()
        val shuffled = ordered.shuffled(random)
        val tray = if (shuffled == ordered) ordered.reversed() else shuffled
        return PuzzleBoard(PuzzleScene.entries.random(random), columns, rows, tray)
    }

    private fun silhouettes(level: Difficulty) = content.silhouettes.targets(level).map { target ->
        ChoiceRound(
            prompt = LocalizedText("Ini bayangan apa?", "Whose shadow is this?"),
            options = pictureOptions(target, content.silhouettes, level),
            answerId = target.name,
            promptVisual = LessonVisual.Silhouette(target),
        )
    }

    private fun sounds(level: Difficulty) = animalSounds.items.targets(level).map { target ->
        val others = (animalSounds.items - target).shuffled(random).take(level.options - 1)
        val sound = checkNotNull(target.caption) { "Bunyi ${target.id} belum diisi" }
        ChoiceRound(
            prompt = LocalizedText("Suara siapa ini?", "Who makes this sound?"),
            speech = LocalizedText("${sound.id} Suara siapa ini?", "${sound.en} Who makes this sound?"),
            options = (others + target).shuffled(random).map { ChoiceOption(it.id, it.visual) },
            answerId = target.id,
            clip = "guess_sound_${target.id}",
        )
    }

    private fun colors(level: Difficulty): List<ChoiceRound> {
        val palette = content.coloredThings.map { it.argb }.distinct()
        return content.coloredThings.targets(level).map { target ->
            val others = (palette - target.argb).shuffled(random).take(level.options - 1)
            ChoiceRound(
                prompt = LocalizedText("Mana warna yang sama?", "Which colour is the same?"),
                options = (others + target.argb).shuffled(random)
                    .map { ChoiceOption(it.toString(16), LessonVisual.ColorBlob(it)) },
                answerId = target.argb.toString(16),
                promptVisual = LessonVisual.Picture(target.picture),
            )
        }
    }

    private fun shapes(level: Difficulty) = content.shapes.targets(level).map { target ->
        ChoiceRound(
            prompt = LocalizedText("Mana bentuk yang sama?", "Which shape is the same?"),
            options = pictureOptions(target, content.shapes, level),
            answerId = target.name,
            promptVisual = LessonVisual.Silhouette(target),
        )
    }

    private fun counting(level: Difficulty) = (1..level.maxCount).toList().targets(level).map { target ->
        val others = ((1..level.maxCount) - target).shuffled(random).take(level.options - 1)
        ChoiceRound(
            prompt = LocalizedText("Ada berapa?", "How many?"),
            options = (others + target).shuffled(random)
                .map { ChoiceOption(it.toString(), LessonVisual.Number(it)) },
            answerId = target.toString(),
            promptVisual = LessonVisual.Count(target, content.countables.random(random)),
        )
    }

    /** Dua keranjang tetap di tempat yang sama selama satu permainan. */
    private fun sorting(level: Difficulty): List<ChoiceRound> {
        val baskets = content.sortGroups.shuffled(random).take(2)
        val options = baskets.map { group ->
            ChoiceOption(group.id, LessonVisual.Group(group.pictures.take(3)))
        }
        return baskets
            .flatMap { group -> group.pictures.drop(3).map { group to it } }
            .shuffled(random)
            .take(level.rounds)
            .map { (group, picture) ->
                ChoiceRound(
                    prompt = LocalizedText("Masuk ke kelompok mana?", "Which group does it belong to?"),
                    options = options,
                    answerId = group.id,
                    promptVisual = LessonVisual.Picture(picture),
                )
            }
    }

    private fun picking(level: Difficulty) = content.pickQuestions.targets(level).map { question ->
        val target = question.matches.random(random)
        val others = question.others.shuffled(random).take(level.options - 1)
        ChoiceRound(
            prompt = question.prompt,
            options = (others + target).shuffled(random).map(::pictureOption),
            answerId = target.name,
        )
    }

    /** Anak kecil mendapat pola AB saja; anak besar juga AAB dan ABC. */
    private fun patterns(level: Difficulty): List<ChoiceRound> {
        val units = if (level.options == 2) listOf("AB") else listOf("AB", "AAB", "ABC")
        return List(level.rounds) { turn ->
            val pictures = content.shapes.shuffled(random).take(3)
            val unit = units[turn % units.size].map { pictures[it - 'A'] }
            val sequence = List(PATTERN_LENGTH) { unit[it % unit.size] }
            val target = sequence.last()
            val others = (unit.distinct() - target + (pictures - unit.toSet())).take(level.options - 1)
            ChoiceRound(
                prompt = LocalizedText("Apa berikutnya?", "What comes next?"),
                options = (others + target).shuffled(random).map(::pictureOption),
                answerId = target.name,
                promptVisual = LessonVisual.Sequence(sequence.dropLast(1)),
            )
        }
    }

    private fun pictureOptions(target: PictureId, pool: List<PictureId>, level: Difficulty) =
        ((pool - target).shuffled(random).take(level.options - 1) + target).shuffled(random).map(::pictureOption)

    private fun pictureOption(picture: PictureId) = ChoiceOption(picture.name, LessonVisual.Picture(picture))

    private fun <T> List<T>.targets(level: Difficulty): List<T> = shuffled(random).take(level.rounds)
}
