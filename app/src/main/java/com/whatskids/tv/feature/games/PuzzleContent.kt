package com.whatskids.tv.feature.games

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.PuzzleBoard
import com.whatskids.tv.domain.model.PuzzleScene
import com.whatskids.tv.feature.common.ActivityFrame
import com.whatskids.tv.feature.common.visuals

/** Perbandingan gambar pemandangan adalah 3:2. */
private val BoardSize = DpSize(width = 360.dp, height = 240.dp)
private val PieceSpacing = 20.dp

/** Papan di atas, potongan yang tersisa di bawah. Petak yang sedang dicari diberi bingkai tebal. */
@Composable
internal fun PuzzleContent(
    state: PuzzleUiState,
    isVoiceMissing: Boolean,
    onPiece: (Int) -> Unit,
) {
    ActivityFrame(
        title = stringResource(CatalogId.PUZZLE.visuals().titleRes),
        position = stringResource(R.string.lesson_position, state.nextSlot, state.board.pieceCount),
        isVoiceMissing = isVoiceMissing,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            Board(state)
            Text(
                text = state.feedback ?: stringResource(R.string.puzzle_instruction),
                style = MaterialTheme.typography.headlineSmall,
            )
            Tray(state, onPiece)
        }
    }
}

@Composable
private fun Board(state: PuzzleUiState) {
    val board = state.board
    val cell = board.cellSize()
    Column(Modifier.background(MaterialTheme.colorScheme.surface)) {
        repeat(board.rows) { row ->
            Row {
                repeat(board.columns) { column ->
                    val slot = row * board.columns + column
                    Box(Modifier.size(cell).slotBorder(slot, state)) {
                        if (slot < state.nextSlot) Piece(board, slot)
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.slotBorder(slot: Int, state: PuzzleUiState): Modifier {
    val color = MaterialTheme.colorScheme.primary
    return when {
        slot < state.nextSlot -> this
        slot == state.nextSlot -> background(MaterialTheme.colorScheme.secondary).border(4.dp, color)
        else -> border(1.dp, color.copy(alpha = 0.3f))
    }
}

@Composable
private fun Tray(state: PuzzleUiState, onPiece: (Int) -> Unit) {
    val remaining = state.remaining
    Row(
        modifier = Modifier.height(state.board.cellSize().height),
        horizontalArrangement = Arrangement.spacedBy(PieceSpacing),
    ) {
        // key: setiap potongan yang terpasang memindahkan fokus ke potongan pertama yang tersisa.
        key(state.nextSlot) {
            remaining.forEachIndexed { index, piece ->
                key(piece) {
                    WkFocusSurface(
                        onClick = { onPiece(piece) },
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        shape = MaterialTheme.shapes.extraSmall,
                        modifier = Modifier
                            .size(state.board.traySize())
                            .testTag(PuzzleTestTags.piece(piece))
                            .focusRequester(rememberInitialFocusRequester(requestFocus = index == 0)),
                    ) {
                        Piece(
                            board = state.board,
                            piece = piece,
                            modifier = Modifier.alpha(if (piece in state.triedPieces) 0.35f else 1f),
                        )
                    }
                }
            }
        }
    }
}

/** Menggambar pemandangan utuh, lalu hanya memperlihatkan petak milik [piece]. */
@Composable
private fun Piece(board: PuzzleBoard, piece: Int, modifier: Modifier = Modifier) {
    val painter = painterResource(board.scene.drawable())
    val column = piece % board.columns
    val row = piece / board.columns
    Canvas(modifier.fillMaxSize()) {
        clipRect {
            translate(left = -column * size.width, top = -row * size.height) {
                with(painter) { draw(Size(size.width * board.columns, size.height * board.rows)) }
            }
        }
    }
}

private fun PuzzleBoard.cellSize() = DpSize(BoardSize.width / columns, BoardSize.height / rows)

/** Enam potongan harus muat dalam satu baris, jadi ukurannya sedikit lebih kecil dari petak. */
private fun PuzzleBoard.traySize(): DpSize {
    val scale = if (columns > 2) 0.95f else 1f
    return cellSize().let { DpSize(it.width * scale, it.height * scale) }
}

@DrawableRes
private fun PuzzleScene.drawable(): Int = when (this) {
    PuzzleScene.FARM -> R.drawable.scene_farm
    PuzzleScene.SEA -> R.drawable.scene_sea
    PuzzleScene.SKY -> R.drawable.scene_sky
    PuzzleScene.NIGHT -> R.drawable.scene_night
}

object PuzzleTestTags {
    fun piece(index: Int): String = "puzzle_piece_$index"
}
