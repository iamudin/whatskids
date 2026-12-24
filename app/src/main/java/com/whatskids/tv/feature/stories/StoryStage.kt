package com.whatskids.tv.feature.stories

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.whatskids.tv.R
import com.whatskids.tv.domain.model.STAGE_HEIGHT
import com.whatskids.tv.domain.model.STAGE_WIDTH
import com.whatskids.tv.domain.model.StoryBackground
import com.whatskids.tv.domain.model.StoryPage
import com.whatskids.tv.feature.common.drawable
import com.whatskids.tv.feature.common.popOnChange

/** Menyusun latar dan tokoh sesuai [page]. [pageKey] memicu animasi muncul saat halaman berganti. */
@Composable
internal fun StoryStage(page: StoryPage, pageKey: Any, width: Dp, modifier: Modifier = Modifier) {
    val unit = width / STAGE_WIDTH
    Box(modifier.size(width = width, height = unit * STAGE_HEIGHT)) {
        Image(
            painter = painterResource(page.background.drawable()),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
        )
        page.sprites.forEachIndexed { index, sprite ->
            Image(
                painter = painterResource(sprite.picture.drawable()),
                contentDescription = null,
                modifier = Modifier
                    .offset(x = unit * sprite.x, y = unit * sprite.y)
                    .size(unit * sprite.size)
                    .popOnChange(pageKey, index),
            )
        }
    }
}

@DrawableRes
private fun StoryBackground.drawable(): Int = when (this) {
    StoryBackground.MEADOW -> R.drawable.bg_meadow
    StoryBackground.FOREST -> R.drawable.bg_forest
    StoryBackground.SEA -> R.drawable.bg_sea
    StoryBackground.NIGHT -> R.drawable.bg_night
    StoryBackground.ROOM -> R.drawable.bg_room
}
