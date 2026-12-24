package com.whatskids.tv.domain.model

/** Belum pernah disimpan ke database. */
const val NEW_ARTWORK_ID = 0L

/** Bidang gambar bebas: kotak-kotak besar supaya mudah dijelajahi dengan D-pad. */
const val DRAWING_COLUMNS = 16
const val DRAWING_ROWS = 10

/** Tanda bagian yang belum diwarnai di [Artwork.cells]. */
const val BLANK_CELL = '.'

/** [code] tersimpan di database, jadi jangan diubah setelah rilis. */
enum class PaintColor(val code: Char, val argb: Long, val label: LocalizedText) {
    RED('r', 0xFFF2443D, LocalizedText("Merah", "Red")),
    ORANGE('o', 0xFFFF8A1F, LocalizedText("Oranye", "Orange")),
    YELLOW('y', 0xFFFFD02E, LocalizedText("Kuning", "Yellow")),
    GREEN('g', 0xFF2FAE5B, LocalizedText("Hijau", "Green")),
    BLUE('b', 0xFF2F7BE8, LocalizedText("Biru", "Blue")),
    PURPLE('p', 0xFF8B4FD9, LocalizedText("Ungu", "Purple")),
    PINK('k', 0xFFFF8FBF, LocalizedText("Merah muda", "Pink")),
    BROWN('n', 0xFF8A5630, LocalizedText("Cokelat", "Brown")),
    BLACK('h', 0xFF22242E, LocalizedText("Hitam", "Black")),
    ;

    companion object {
        fun fromCode(code: Char): PaintColor? = entries.find { it.code == code }
    }
}

/**
 * Hasil karya anak. [cells] berisi satu huruf warna untuk setiap bagian gambar: bagian ke-n pada
 * gambar mewarnai, atau kotak ke-n (kiri ke kanan, atas ke bawah) pada gambar bebas.
 */
data class Artwork(
    val id: Long,
    val template: CatalogId,
    val cells: String,
) {
    val isBlank: Boolean get() = cells.all { it == BLANK_CELL }

    fun painted(index: Int, code: Char): Artwork =
        copy(cells = cells.replaceRange(index, index + 1, code.toString()))
}
