package com.whatskids.tv

import androidx.activity.compose.setContent
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.whatskids.tv.core.designsystem.theme.WhatsKidsTheme
import com.whatskids.tv.domain.model.AccountProblem
import com.whatskids.tv.feature.parental.AccountForm
import com.whatskids.tv.feature.parental.AccountFormContent
import com.whatskids.tv.feature.parental.CredentialTestTags
import com.whatskids.tv.feature.parental.KeyboardTestTags
import com.whatskids.tv.feature.parental.ParentOverlay
import com.whatskids.tv.testing.TvRemote
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Formulir akun saja, karena build tanpa google-services.json tidak menampilkan tombol masuk. */
@RunWith(AndroidJUnit4::class)
class CredentialFormTest {

    private val remote = TvRemote()
    private lateinit var activity: ActivityScenario<MainActivity>
    private var submitted: Pair<String, String>? = null

    @After
    fun close() = activity.close()

    @Test
    fun emailAndPasswordCanBeTypedWithTheRemote() {
        show(ParentOverlay.Account(AccountForm.REGISTER, problem = AccountProblem.WEAK_PASSWORD))
        remote.assertFocused(key('q')).ok().right().assertFocused(key('w')).ok().assertText("qw|")
        repeat(4) { remote.down() }
        remote.assertFocused(CredentialTestTags.SUBMIT).ok()

        remote.up().assertFocused(KeyboardTestTags.CASE).ok()
        remote.up().assertFocused(key('Z')).ok().assertText("•|").capture("58-akun")
        remote.down().assertFocused(KeyboardTestTags.CASE).right().assertFocused(KeyboardTestTags.SYMBOLS).ok()
        remote.up().up().assertFocused(key('@')).ok().assertText("••|")

        remote.down().down().assertFocused(KeyboardTestTags.SYMBOLS).down().assertFocused(CredentialTestTags.SUBMIT)
        remote.right().assertFocused(CredentialTestTags.SHOW).ok().assertText("Z@|").capture("59-simbol")
        remote.left().assertFocused(CredentialTestTags.SUBMIT).ok()
        remote.assertFocused(CredentialTestTags.SUBMIT)
        assertEquals("qw" to "Z@", submitted)
    }

    @Test
    fun deletingTheAccountAsksOnlyForThePassword() {
        show(ParentOverlay.Account(AccountForm.DELETE_ACCOUNT))
        remote.assertFocused(key('q')).ok().assertText("•|").capture("60-hapus-akun")
        repeat(4) { remote.down() }
        remote.assertFocused(CredentialTestTags.SUBMIT).ok().assertFocused(CredentialTestTags.SUBMIT)
        assertEquals("" to "q", submitted)
    }

    private fun show(overlay: ParentOverlay.Account) {
        activity = ActivityScenario.launch(MainActivity::class.java)
        activity.onActivity {
            it.setContent {
                WhatsKidsTheme { AccountFormContent(overlay) { email, password -> submitted = email to password } }
            }
        }
    }

    private fun key(char: Char) = KeyboardTestTags.key(char)
}
