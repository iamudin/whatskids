package com.whatskids.tv.testing

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.whatskids.tv.MainActivity
import com.whatskids.tv.WhatsKidsApplication
import com.whatskids.tv.di.DefaultAppContainer
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.NewChildProfile
import com.whatskids.tv.domain.model.RowKind
import com.whatskids.tv.feature.common.catalogCardTag
import com.whatskids.tv.feature.home.HomeTestTags
import com.whatskids.tv.feature.profile.ProfilesTestTags
import kotlinx.coroutines.runBlocking
import org.junit.rules.ExternalResource

/** Seperti aplikasi yang baru dipasang: tanpa profil, tanpa PIN, berbahasa Indonesia. */
fun resetApp(container: DefaultAppContainer) {
    container.database.clearAllTables()
    ApplicationProvider.getApplicationContext<WhatsKidsApplication>()
        .getSharedPreferences("parent_lock", Context.MODE_PRIVATE).edit().clear().commit()
    container.appSettings.setInterfaceLanguage(LearningLanguage.INDONESIAN)
    container.appSettings.setMayDownloadVideos(false)
}

/** Menyiapkan aplikasi kosong untuk setiap test, dan menutupnya kembali. */
class TvApp : ExternalResource() {

    val container =
        ApplicationProvider.getApplicationContext<WhatsKidsApplication>().container as DefaultAppContainer
    val remote = TvRemote()
    var profileId = 0L
        private set

    private var activity: ActivityScenario<MainActivity>? = null

    override fun before() = resetApp(container)

    override fun after() {
        activity?.close()
    }

    /** Membuat satu anak bernama Budi, lalu masuk ke Home. */
    fun openHome(ageGroup: AgeGroup) {
        profileId = runBlocking {
            container.profileRepository.addProfile(
                NewChildProfile("Budi", Avatar.PANDA, ageGroup, LearningLanguage.INDONESIAN),
            )
        }
        activity = ActivityScenario.launch(MainActivity::class.java)
        remote.assertFocused(ProfilesTestTags.profile(profileId)).ok().assertFocused(HomeTestTags.START)
    }

    /** Membuka salah satu kartu menu utama dari Home. */
    fun openSection(section: CatalogId) {
        val sections = CatalogId.entries.take(SECTION_COUNT).map(::card)
        remote.down()
        moveInRow(sections, card(section))
        remote.ok()
    }

    /** Bergerak kiri atau kanan sampai [target] fokus. */
    fun moveInRow(row: List<String>, target: String) {
        var position = row.indexOf(remote.awaitFocusIn(row))
        val goal = row.indexOf(target)
        while (position != goal) {
            if (position < goal) remote.right() else remote.left()
            position += if (position < goal) 1 else -1
            remote.assertFocused(row[position])
        }
    }

    fun card(id: CatalogId): String = catalogCardTag(RowKind.SECTION, id)

    private companion object {
        const val SECTION_COUNT = 6
    }
}
