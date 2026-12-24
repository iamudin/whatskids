package com.whatskids.tv.feature.creative

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import com.whatskids.tv.core.designsystem.theme.WhatsKidsColors
import com.whatskids.tv.domain.model.Artwork
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.DRAWING_COLUMNS
import com.whatskids.tv.domain.model.DRAWING_ROWS
import com.whatskids.tv.domain.model.PaintColor

private const val OUTLINE_WIDTH = 2f
private const val CURSOR_WIDTH = 4.5f

/** Menggambar karya di lembar kerja maupun galeri. [cursor] null menyembunyikan penunjuk. */
@Composable
internal fun ArtworkCanvas(artwork: Artwork, cursor: Int?, modifier: Modifier = Modifier) {
    if (artwork.template == CatalogId.DRAWING) {
        DrawingCanvas(artwork, cursor, modifier)
    } else {
        ColoringCanvas(artwork, cursor, modifier)
    }
}

private class TemplatePaths(template: ColoringTemplate) {
    val regions: List<Path> = template.regions.map(::parse)
    val details: List<Path> = template.details.map(::parse)

    private fun parse(data: String) = PathParser().parsePathString(data).toPath()
}

@Composable
private fun ColoringCanvas(artwork: Artwork, cursor: Int?, modifier: Modifier) {
    val template = coloringTemplates[artwork.template] ?: return
    val paths = remember(template) { TemplatePaths(template) }
    Canvas(modifier) {
        scale(scale = size.minDimension / TEMPLATE_SIZE, pivot = Offset.Zero) {
            val outline = Stroke(OUTLINE_WIDTH, cap = StrokeCap.Round, join = StrokeJoin.Round)
            paths.regions.forEachIndexed { index, path ->
                drawPath(path, artwork.colorAt(index) ?: WhatsKidsColors.White)
                drawPath(path, WhatsKidsColors.Navy, style = outline)
            }
            paths.details.forEach { drawPath(it, WhatsKidsColors.Navy, style = outline) }
            cursor?.let { drawCursor(paths.regions[it]) }
        }
    }
}

/** Dua garis berlapis, supaya penunjuk terlihat di atas warna apa pun. */
private fun DrawScope.drawCursor(path: Path) {
    drawPath(path, WhatsKidsColors.White, style = Stroke(CURSOR_WIDTH, join = StrokeJoin.Round))
    drawPath(path, WhatsKidsColors.Focus, style = Stroke(CURSOR_WIDTH * 0.6f, join = StrokeJoin.Round))
}

@Composable
private fun DrawingCanvas(artwork: Artwork, cursor: Int?, modifier: Modifier) {
    Canvas(modifier) {
        val cell = Size(size.width / DRAWING_COLUMNS, size.height / DRAWING_ROWS)
        fun corner(index: Int) =
            Offset(index % DRAWING_COLUMNS * cell.width, index / DRAWING_COLUMNS * cell.height)

        artwork.cells.indices.forEach { index ->
            artwork.colorAt(index)?.let { drawRect(it, corner(index), cell) }
        }
        if (cursor != null) {
            val line = WhatsKidsColors.Navy.copy(alpha = 0.12f)
            for (column in 1 until DRAWING_COLUMNS) {
                drawLine(line, Offset(column * cell.width, 0f), Offset(column * cell.width, size.height))
            }
            for (row in 1 until DRAWING_ROWS) {
                drawLine(line, Offset(0f, row * cell.height), Offset(size.width, row * cell.height))
            }
            val border = cell.width * 0.16f
            drawRect(WhatsKidsColors.White, corner(cursor), cell, style = Stroke(border))
            drawRect(WhatsKidsColors.Focus, corner(cursor), cell, style = Stroke(border * 0.6f))
        }
    }
}

private fun Artwork.colorAt(index: Int): Color? = PaintColor.fromCode(cells[index])?.let { Color(it.argb) }
