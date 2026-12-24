package com.whatskids.tv.data.sync

import com.whatskids.tv.data.local.HabitCheckEntity
import com.whatskids.tv.data.local.ProfileEntity
import com.whatskids.tv.data.local.SyncDao
import com.whatskids.tv.data.remote.CloudChild
import com.whatskids.tv.data.remote.CloudProgress
import com.whatskids.tv.data.remote.FamilyCloud
import com.whatskids.tv.data.remote.ProgressKind
import java.util.UUID
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Membaca ulang sedikit perubahan terakhir, untuk berjaga dari tulisan yang datang bersamaan. */
private const val OVERLAP_MS = 60_000L

/**
 * Menyamakan profil dan kemajuan anak antara TV ini dan akun orang tua. TV selalu bekerja dari
 * Room; proses ini aman diulang dan boleh terputus di langkah mana pun.
 */
class FamilySync(
    private val dao: SyncDao,
    private val cloud: FamilyCloud,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {

    private val lock = Mutex()

    /** [accountUid] dibaca setelah giliran didapat: selama menunggu, orang tua bisa saja sudah keluar. */
    suspend fun sync(accountUid: () -> String?) = lock.withLock { accountUid()?.let { syncAccount(it) } }

    /**
     * Menghapus data anak di cloud lalu akunnya, tanpa menyentuh profil di TV. Sinkronisasi menunggu
     * sampai selesai, supaya data yang hilang dari cloud tidak dikira dihapus dari TV lain.
     */
    suspend fun eraseAccount(accountUid: String, deleteAccount: suspend () -> Unit) = lock.withLock {
        dao.releaseAccount(accountUid)
        cloud.children(accountUid).forEach { cloud.deleteChild(accountUid, it.id) }
        deleteAccount()
    }

    private suspend fun syncAccount(accountUid: String) {
        dao.deletedChildren(accountUid).forEach {
            cloud.deleteChild(accountUid, it.remoteId)
            dao.forgetDeleted(it.remoteId)
        }
        syncChildren(accountUid)
        dao.profiles().filter { it.accountUid == accountUid }.forEach { syncProgress(accountUid, it) }
    }

    /** Profil milik akun lain tidak disentuh. Bila sebuah profil berubah di dua TV, yang terbaru menang. */
    private suspend fun syncChildren(accountUid: String) {
        val remaining = cloud.children(accountUid).associateBy { it.id }.toMutableMap()
        for (profile in dao.profiles()) {
            val saved = remaining.remove(profile.remoteId)
            when {
                profile.accountUid.isEmpty() -> upload(accountUid, profile)
                profile.accountUid != accountUid -> Unit
                // Pernah tersimpan di akun ini lalu hilang: orang tua menghapusnya di TV lain.
                saved == null -> dao.deleteProfile(profile.id)
                profile.updatedAt > saved.updatedAt -> cloud.saveChild(accountUid, profile.toCloud(profile.remoteId))
                profile.updatedAt < saved.updatedAt -> saved.applyTo(profile.id)
            }
        }
        remaining.values.forEach { dao.insertProfile(it.toEntity(accountUid)) }
    }

    /** Id disimpan sebelum mengirim, sehingga pengiriman yang terputus tidak membuat profil ganda. */
    private suspend fun upload(accountUid: String, profile: ProfileEntity) {
        val remoteId = profile.remoteId.ifEmpty { newId().also { dao.setRemoteId(profile.id, it) } }
        cloud.saveChild(accountUid, profile.toCloud(remoteId))
        dao.setAccount(profile.id, accountUid)
    }

    private suspend fun syncProgress(accountUid: String, profile: ProfileEntity) {
        val since = (profile.pulledUntil - OVERLAP_MS).coerceAtLeast(0)
        val page = cloud.progressSince(accountUid, profile.remoteId, since)
        dao.transaction { page.items.forEach { receive(profile.id, it) } }
        send(accountUid, profile)
        dao.setPulledUntil(profile.id, maxOf(page.latestMs, profile.pulledUntil))
    }

    private suspend fun receive(profileId: Long, remote: CloudProgress) = when (remote.kind) {
        ProgressKind.LESSON -> {
            val local = dao.lessons(profileId).find { it.topicKey == remote.itemKey }
            val merged = local?.let { merge(it.toCloud(), remote, it.isUnsent) } ?: remote
            val (revision, synced) = nextRevision(local?.revision, isSameAsCloud = merged == remote)
            dao.upsertLesson(merged.toLesson(profileId, revision, synced))
        }
        ProgressKind.VIDEO -> {
            val local = dao.videos(profileId).find { it.videoKey == remote.itemKey }
            val merged = local?.let { merge(it.toCloud(), remote, it.isUnsent) } ?: remote
            val (revision, synced) = nextRevision(local?.revision, isSameAsCloud = merged == remote)
            dao.upsertVideo(merged.toVideo(profileId, revision, synced))
        }
        ProgressKind.HABIT -> {
            dao.insertHabit(HabitCheckEntity(profileId, remote.itemKey, remote.epochDay))
            dao.markHabitSent(profileId, remote.itemKey, remote.epochDay)
        }
    }

    /** Nomor perubahan baru, dan nomor terakhir yang sudah sama dengan cloud. */
    private fun nextRevision(current: Long?, isSameAsCloud: Boolean): Pair<Long, Long> {
        val next = (current ?: 0) + 1
        return next to if (isSameAsCloud) next else next - 1
    }

    /** Ditandai terkirim sesuai nomor yang dibaca, jadi perubahan saat mengirim tidak ikut tertandai. */
    private suspend fun send(accountUid: String, profile: ProfileEntity) {
        val lessons = dao.lessons(profile.id).filter { it.isUnsent }
        val videos = dao.videos(profile.id).filter { it.isUnsent }
        val habits = dao.unsentHabits(profile.id)
        val items = lessons.map { it.toCloud() } + videos.map { it.toCloud() } +
            habits.map { CloudProgress(ProgressKind.HABIT, it.habitKey, epochDay = it.epochDay) }
        if (items.isEmpty()) return

        cloud.saveProgress(accountUid, profile.remoteId, items)
        dao.transaction {
            lessons.forEach { dao.markLessonSent(profile.id, it.topicKey, it.revision) }
            videos.forEach { dao.markVideoSent(profile.id, it.videoKey, it.revision) }
            habits.forEach { dao.markHabitSent(profile.id, it.habitKey, it.epochDay) }
        }
    }

    private suspend fun CloudChild.applyTo(profileId: Long) =
        dao.updateIfOlder(profileId, nickname, avatarKey, ageGroupKey, languageKey, updatedAt)

    private fun ProfileEntity.toCloud(remoteId: String) =
        CloudChild(remoteId, nickname, avatarKey, ageGroupKey, languageKey, updatedAt)

    private fun CloudChild.toEntity(accountUid: String) = ProfileEntity(
        nickname = nickname,
        avatarKey = avatarKey,
        ageGroupKey = ageGroupKey,
        languageKey = languageKey,
        remoteId = id,
        accountUid = accountUid,
        updatedAt = updatedAt,
    )
}
