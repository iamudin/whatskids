package com.whatskids.tv.feature.common

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens

/** Tinggi judul baris beserta jaraknya, supaya judul ikut terlihat saat kartunya fokus. */
private val RowTitleSpace = 60.dp

/**
 * Bawaan TV selalu menggeser elemen fokus ke 30% layar, sehingga header terpotong begitu Home
 * dibuka. Di sini daftar hanya bergeser bila elemen fokus keluar dari area aman.
 */
@OptIn(ExperimentalFoundationApi::class)
internal class CatalogScrollSpec(density: Density) : BringIntoViewSpec {

    private val topMargin = with(density) { RowTitleSpace.toPx() }
    private val bottomMargin = with(density) { WhatsKidsDimens.SafeVertical.toPx() }

    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        val hiddenAbove = offset - topMargin
        val hiddenBelow = offset + size + bottomMargin - containerSize
        return when {
            hiddenAbove < 0f -> hiddenAbove
            hiddenBelow > 0f -> hiddenBelow
            else -> 0f
        }
    }
}
