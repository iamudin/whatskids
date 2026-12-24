package com.whatskids.tv

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.whatskids.tv.core.common.AndroidLogger
import com.whatskids.tv.core.database.WhatsKidsDatabase
import com.whatskids.tv.data.remote.CloudProgress
import com.whatskids.tv.data.remote.FirebaseAccountRepository
import com.whatskids.tv.data.remote.FirebaseServices
import com.whatskids.tv.data.remote.FirestoreCatalogCloud
import com.whatskids.tv.data.remote.FirestoreFamilyCloud
import com.whatskids.tv.data.repository.RoomHabitRepository
import com.whatskids.tv.data.repository.RoomProfileRepository
import com.whatskids.tv.data.repository.RoomProgressRepository
import com.whatskids.tv.data.repository.RoomVideoHistoryRepository
import com.whatskids.tv.data.sync.FamilySync
import com.whatskids.tv.domain.model.AccountProblem
import com.whatskids.tv.domain.model.AccountResult
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.NewChildProfile
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

private const val HOST = "10.0.2.2"
private const val PROJECT = "demo-whatskids"
private const val PASSWORD = "sandi-uji-123"

/**
 * Dua TV dengan satu akun orang tua, memakai Firebase Emulator di komputer. Dilewati bila emulator
 * tidak menyala. Awalan "demo-" membuat Firebase menolak menghubungi proyek sungguhan.
 */
@RunWith(AndroidJUnit4::class)
class FamilySyncTest {

    private class Tv(context: android.content.Context, family: FirestoreFamilyCloud, var clock: Long) {
        val database = Room.inMemoryDatabaseBuilder(context, WhatsKidsDatabase::class.java).build()
        val profiles = RoomProfileRepository(database.profileDao()) { clock }
        val progress = RoomProgressRepository(database.lessonProgressDao()) { clock }
        val videos = RoomVideoHistoryRepository(database.videoProgressDao()) { clock }
        val habits = RoomHabitRepository(database.habitCheckDao())
        val sync = FamilySync(database.syncDao(), family)

        suspend fun child() = profiles.observeProfiles().first().single()
        suspend fun lesson() = progress.observeProgress(child().id).first().single()
    }

    private lateinit var firebase: FirebaseServices
    private lateinit var family: FirestoreFamilyCloud
    private lateinit var livingRoom: Tv
    private lateinit var bedroom: Tv
    private val email = "uji-${UUID.randomUUID()}@contoh.test"

    private val account by lazy {
        FirebaseAccountRepository(firebase.auth, AndroidLogger(isDebug = true), livingRoom.sync::eraseAccount)
    }

    @Before
    fun connect() {
        assumeTrue("Firebase Emulator tidak menyala", isEmulatorRunning())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        firebase = shared ?: FirebaseServices(
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setProjectId(PROJECT)
                    .setApplicationId("1:0:android:0")
                    .setApiKey("contoh-bukan-kunci-sungguhan")
                    .setStorageBucket("$PROJECT.appspot.com")
                    .build(),
                "uji",
            ),
        ).also {
            it.auth.useEmulator(HOST, 9099)
            it.firestore.useEmulator(HOST, 8080)
            shared = it
        }
        family = FirestoreFamilyCloud(firebase.firestore)
        livingRoom = Tv(context, family, clock = 1_000)
        bedroom = Tv(context, family, clock = 1_000)
    }

    @After
    fun close() {
        if (!::livingRoom.isInitialized) return
        firebase.auth.signOut()
        livingRoom.database.close()
        bedroom.database.close()
    }

    @Test
    fun progressTravelsBetweenTwoTvs() = runBlocking {
        val uid = register()
        val child = livingRoom.profiles.addProfile(budi)
        livingRoom.progress.recordSeen(child, CatalogId.COLORS, index = 2)
        livingRoom.videos.setFavorite(child, CatalogId.VIDEO_COUNT, isFavorite = true)
        livingRoom.habits.check(child, CatalogId.WASH_HANDS)
        livingRoom.sync.sync { uid }
        bedroom.sync.sync { uid }

        assertEquals("Budi", bedroom.child().nickname)
        assertEquals(2, bedroom.lesson().lastIndex)
        assertTrue(bedroom.videos.observeHistory(bedroom.child().id).first().single().isFavorite)
        assertEquals(CatalogId.WASH_HANDS, bedroom.habits.observeChecks(bedroom.child().id).first().single().habit)

        // Keduanya bermain tanpa internet, lalu tersambung lagi.
        livingRoom.clock = 2_000
        repeat(2) { livingRoom.progress.recordCompleted(child, CatalogId.COLORS) }
        bedroom.clock = 3_000
        bedroom.progress.recordSeen(bedroom.child().id, CatalogId.COLORS, index = 4)
        livingRoom.sync.sync { uid }
        bedroom.sync.sync { uid }
        livingRoom.sync.sync { uid }

        for (tv in listOf(livingRoom, bedroom)) {
            assertEquals(4, tv.lesson().lastIndex)
            assertEquals(2, tv.lesson().completions)
            assertTrue(tv.database.syncDao().lessons(tv.child().id).none { it.isUnsent })
        }
    }

    @Test
    fun deletedProfileDisappearsEverywhere() = runBlocking {
        val uid = register()
        val child = livingRoom.profiles.addProfile(budi)
        livingRoom.progress.recordSeen(child, CatalogId.COLORS, index = 2)
        livingRoom.sync.sync { uid }
        bedroom.sync.sync { uid }

        livingRoom.profiles.deleteProfile(child)
        livingRoom.sync.sync { uid }
        bedroom.sync.sync { uid }

        assertTrue(family.children(uid).isEmpty())
        assertTrue(bedroom.profiles.observeProfiles().first().isEmpty())
    }

    @Test
    fun deletingTheAccountErasesTheCloudButKeepsThisTv() = runBlocking {
        val uid = register()
        val child = livingRoom.profiles.addProfile(budi)
        livingRoom.progress.recordSeen(child, CatalogId.COLORS, index = 2)
        livingRoom.sync.sync { uid }

        assertEquals(AccountResult.Failed(AccountProblem.WRONG_CREDENTIALS), account.deleteAccount("salah-123"))
        assertEquals(AccountResult.Success, account.deleteAccount(PASSWORD))

        assertNull(firebase.auth.currentUser)
        assertEquals(2, livingRoom.lesson().lastIndex)
        assertEquals(AccountResult.Failed(AccountProblem.WRONG_CREDENTIALS), account.signIn(email, PASSWORD))

        // Akun baru mendapat salinan lengkap dari TV ini, dan akun lama tidak meninggalkan apa pun.
        val newUid = register()
        assertTrue(family.children(newUid).isEmpty())
        livingRoom.sync.sync { newUid }
        val cloudChild = family.children(newUid).single()
        val copied: List<CloudProgress> = family.progressSince(newUid, cloudChild.id, 0).items
        assertEquals("colors", copied.single().itemKey)
    }

    @Test
    fun profilesOfAnotherAccountAreNotCopied() = runBlocking {
        val first = register()
        livingRoom.profiles.addProfile(budi)
        livingRoom.sync.sync { first }
        account.signOut()

        val second = register("lain-$email")
        livingRoom.sync.sync { second }

        assertTrue(family.children(second).isEmpty())
        assertEquals("Budi", livingRoom.child().nickname)
    }

    @Test
    fun catalogShowsOnlyCompletePublishedVideos() = runBlocking {
        writeContent("terbit", isPublished = true)
        writeContent("draf", isPublished = false)
        writeContent("luar", isPublished = true, media = "https://contoh.com/video.mp4")

        val video = FirestoreCatalogCloud(firebase.firestore).publishedVideos().single()

        assertEquals("terbit", video.id)
        assertEquals("contents/terbit/video.mp4", video.mediaPath)
        assertEquals(true, video.isOfflineAllowed)
    }

    private suspend fun register(address: String = email): String {
        assertEquals(AccountResult.Success, account.register(address, PASSWORD))
        return checkNotNull(firebase.auth.currentUser).uid
    }

    /** Menulis sebagai administrator lewat jalur khusus emulator. */
    private fun writeContent(id: String, isPublished: Boolean, media: String = "contents/$id/video.mp4") {
        val body = """{"fields": {
            "title": {"stringValue": "Judul $id"}, "contentType": {"stringValue": "video"},
            "ageMin": {"integerValue": "2"}, "ageMax": {"integerValue": "5"}, "language": {"stringValue": "id"},
            "thumbnail": {"stringValue": "contents/$id/gambar.jpg"}, "mediaUrl": {"stringValue": "$media"},
            "isOffline": {"booleanValue": true}, "isPublished": {"booleanValue": $isPublished},
            "sortOrder": {"integerValue": "1"}, "updatedAt": {"timestampValue": "2026-12-24T00:00:00Z"}
        }}"""
        val url = "http://$HOST:8080/v1/projects/$PROJECT/databases/(default)/documents/contents?documentId=$id"
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.setRequestProperty("Authorization", "Bearer owner")
        connection.setRequestProperty("Content-Type", "application/json")
        connection.outputStream.use { it.write(body.toByteArray()) }
        assertTrue("Gagal menulis $id", connection.responseCode in listOf(200, 409))
    }

    private fun isEmulatorRunning(): Boolean = runCatching {
        Socket().use { it.connect(InetSocketAddress(HOST, 8080), 2_000) }
    }.isSuccess

    private companion object {
        val budi = NewChildProfile("Budi", Avatar.FOX, AgeGroup.TWO_TO_THREE, LearningLanguage.INDONESIAN)

        /** Emulator hanya boleh dipasang sekali untuk setiap FirebaseApp. */
        var shared: FirebaseServices? = null
    }
}
