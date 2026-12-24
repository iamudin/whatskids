package com.whatskids.tv

import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.whatskids.tv.di.DefaultAppContainer
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.LessonPhrases
import com.whatskids.tv.domain.model.NewChildProfile
import com.whatskids.tv.domain.model.RowKind
import com.whatskids.tv.feature.choice.ChoiceTestTags
import com.whatskids.tv.feature.common.ActivityTestTags
import com.whatskids.tv.feature.common.catalogCardTag
import com.whatskids.tv.feature.games.PuzzleTestTags
import com.whatskids.tv.feature.home.HomeTestTags
import com.whatskids.tv.feature.profile.ProfilesTestTags
import com.whatskids.tv.testing.TvRemote
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

private const val ANSWER_TIMEOUT_MS = 1_500L

@RunWith(AndroidJUnit4::class)
class GameFlowTest {

    private val container =
        ApplicationProvider.getApplicationContext<WhatsKidsApplication>().container as DefaultAppContainer
    private val remote = TvRemote()
    private val praises = LessonPhrases.praises.map { it.id }
    private var activity: ActivityScenario<MainActivity>? = null

    private val guessing =
        listOf(CatalogId.GUESS_PICTURE, CatalogId.GUESS_SOUND, CatalogId.PICK_PICTURE, CatalogId.COUNT_OBJECTS)
    private val matching =
        listOf(CatalogId.MATCH_COLOR, CatalogId.MATCH_SHAPE, CatalogId.PUZZLE, CatalogId.SORT_OBJECTS)

    @Before
    fun startWithoutProfiles() = container.database.clearAllTables()

    @After
    fun closeApp() {
        activity?.close()
    }

    @Test
    fun everyChoiceGameOpensAndReturnsToItsCard() {
        openGames(AgeGroup.FOUR_TO_FIVE)
        remote.capture("20-bermain")
        openEachGame(guessing)
        guessing.drop(1).forEach { _ -> remote.left() }
        remote.assertFocused(card(guessing.first()))
        remote.down().awaitFocusIn(matching.map(::card))
        remote.assertFocused(card(matching.first()))
        openEachGame(matching - CatalogId.PUZZLE)
    }

    @Test
    fun childFinishesAGameByTryingAndEarnsAStar() {
        openGames(AgeGroup.TWO_TO_THREE)
        remote.ok()
        repeat(4) { round -> findAnswer(round + 1) }
        remote.assertFocused(ActivityTestTags.DONE).assertText("Hebat, Budi!")

        remote.right().assertFocused(ActivityTestTags.AGAIN).ok()
        remote.assertText("1 dari 4").back()
        remote.assertFocused(card(guessing.first())).assertDescription("1 bintang")
    }

    @Test
    fun childFinishesThePuzzle() {
        openGames(AgeGroup.FOUR_TO_FIVE)
        remote.down().awaitFocusIn(matching.map(::card))
        remote.assertFocused(card(CatalogId.MATCH_COLOR)).right().right().assertFocused(card(CatalogId.PUZZLE)).ok()

        val pieces = (0 until 6).map(PuzzleTestTags::piece)
        pieces.forEachIndexed { slot, piece ->
            val remaining = pieces.drop(slot)
            var focused = remote.awaitFocusIn(remaining)
            while (focused != piece) {
                remote.right()
                focused = remote.awaitFocusIn(remaining - focused)
            }
            if (slot == 3) remote.capture("22-puzzle")
            remote.ok()
            if (slot < pieces.lastIndex) remote.assertText("${slot + 1} dari 6")
        }
        remote.assertFocused(ActivityTestTags.DONE)
    }

    private fun openEachGame(games: List<CatalogId>) {
        games.forEachIndexed { index, game ->
            if (index > 0) moveRightTo(card(game))
            remote.assertFocused(card(game)).ok()
            remote.awaitAny(ChoiceTestTags.PROMPT)
            remote.capture("21-${game.key}")
            remote.back().assertFocused(card(game))
        }
    }

    private fun moveRightTo(tag: String) {
        val row = (guessing + matching).map(::card)
        var focused = remote.awaitFocusIn(row)
        while (focused != tag) {
            remote.right()
            focused = remote.awaitFocusIn(row - focused)
        }
    }

    /** Seperti anak yang belum tahu jawabannya: mencoba pilihan satu per satu sampai dipuji. */
    private fun findAnswer(round: Int) {
        remote.assertText("$round dari 4")
        remote.ok()
        if (!remote.seesAnyText(praises, ANSWER_TIMEOUT_MS)) {
            remote.assertText(LessonPhrases.tryAgain.id).right().ok()
        }
        remote.awaitGone("$round dari 4")
    }

    private fun openGames(ageGroup: AgeGroup) {
        val id = runBlocking {
            container.profileRepository.addProfile(
                NewChildProfile("Budi", Avatar.FOX, ageGroup, LearningLanguage.INDONESIAN),
            )
        }
        activity = ActivityScenario.launch(MainActivity::class.java)
        remote.assertFocused(ProfilesTestTags.profile(id)).ok().assertFocused(HomeTestTags.START)
        remote.down()
        val sections = listOf(CatalogId.LEARNING, CatalogId.GAMES).map(::card)
        if (remote.awaitFocusIn(sections) != card(CatalogId.GAMES)) remote.right()
        remote.assertFocused(card(CatalogId.GAMES)).ok().assertFocused(card(guessing.first()))
    }

    private fun card(id: CatalogId) = catalogCardTag(RowKind.SECTION, id)
}
