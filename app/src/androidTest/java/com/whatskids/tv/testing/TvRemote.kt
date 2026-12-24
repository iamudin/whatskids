package com.whatskids.tv.testing

import android.os.Build
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import java.io.File
import org.junit.Assert.fail

/** Menekan tombol D-pad sungguhan, sama seperti remote TV, lalu memeriksa apa yang fokus. */
class TvRemote {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)

    fun right() = also { device.pressDPadRight() }
    fun left() = also { device.pressDPadLeft() }
    fun up() = also { device.pressDPadUp() }
    fun down() = also { device.pressDPadDown() }
    fun ok() = also { device.pressDPadCenter() }
    fun back() = also { device.pressBack() }

    fun assertFocused(tag: String) = also {
        if (!waitFor(By.res(tag).focused(true))) fail("Elemen '$tag' seharusnya fokus, tetapi ${describeFocus()}")
    }

    fun assertText(text: String) = also {
        if (!waitFor(By.text(text))) fail("Teks '$text' tidak tampil, ${describeFocus()}")
    }

    fun assertDescription(description: String) = also {
        if (!waitFor(By.desc(description))) fail("Keterangan '$description' tidak ada, ${describeFocus()}")
    }

    /** Untuk elemen berbentuk lingkaran: bila terpotong tepi layar, tinggi dan lebarnya berbeda. */
    fun assertCircleNotClipped(tag: String) = also {
        if (!waitFor(By.res(tag))) fail("Elemen '$tag' tidak tampil")
        SystemClock.sleep(ANIMATION_MS)
        clearAccessibilityCache()
        val bounds = device.findObject(By.res(tag)).visibleBounds
        if (bounds.width() != bounds.height()) fail("Elemen '$tag' terpotong: $bounds")
    }

    /** Menunggu sampai yang fokus adalah salah satu [tags], lalu mengembalikannya. */
    fun awaitFocusIn(tags: List<String>): String {
        val deadline = SystemClock.uptimeMillis() + TIMEOUT_MS
        while (SystemClock.uptimeMillis() < deadline) {
            focusedTag()?.takeIf { it in tags }?.let { return it }
            SystemClock.sleep(POLL_MS)
        }
        throw AssertionError("Fokus seharusnya di salah satu $tags, tetapi ${describeFocus()}")
    }

    /** Teks pada elemen [tag], setelah elemen itu tampil. */
    fun textOf(tag: String): String {
        if (!waitFor(By.res(tag))) fail("Elemen '$tag' tidak tampil, ${describeFocus()}")
        return device.findObject(By.res(tag)).text
    }

    /** Menunggu salah satu [tags] tampil di layar, tidak harus fokus. */
    fun awaitAny(vararg tags: String): String {
        val deadline = SystemClock.uptimeMillis() + TIMEOUT_MS
        while (SystemClock.uptimeMillis() < deadline) {
            clearAccessibilityCache()
            tags.firstOrNull { device.hasObject(By.res(it)) }?.let { return it }
            SystemClock.sleep(POLL_MS)
        }
        throw AssertionError("Tidak ada yang tampil dari ${tags.toList()}, ${describeFocus()}")
    }

    /** True bila salah satu [texts] tampil dalam [timeoutMs]. */
    fun seesAnyText(texts: List<String>, timeoutMs: Long): Boolean {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            clearAccessibilityCache()
            if (texts.any { device.hasObject(By.text(it)) }) return true
            SystemClock.sleep(POLL_MS)
        }
        return false
    }

    /** Menunggu [text] hilang, misalnya karena soal berganti. */
    fun awaitGone(text: String) {
        val deadline = SystemClock.uptimeMillis() + TIMEOUT_MS
        while (SystemClock.uptimeMillis() < deadline) {
            clearAccessibilityCache()
            if (!device.hasObject(By.text(text))) return
            SystemClock.sleep(POLL_MS)
        }
        fail("Teks '$text' tidak kunjung hilang, ${describeFocus()}")
    }

    /** Menyimpan gambar dan susunan layar untuk diperiksa di CI. */
    fun capture(name: String) = also {
        SystemClock.sleep(ANIMATION_MS)
        clearAccessibilityCache()
        val folder = checkNotNull(instrumentation.targetContext.getExternalFilesDir("layar"))
        device.takeScreenshot(File(folder, "$name.png"))
        device.dumpWindowHierarchy(File(folder, "$name.xml"))
    }

    private fun waitFor(selector: BySelector): Boolean {
        val deadline = SystemClock.uptimeMillis() + TIMEOUT_MS
        while (SystemClock.uptimeMillis() < deadline) {
            clearAccessibilityCache()
            if (device.hasObject(selector)) return true
            SystemClock.sleep(POLL_MS)
        }
        return false
    }

    private fun focusedTag(): String? {
        clearAccessibilityCache()
        return runCatching { device.findObject(By.focused(true))?.resourceName }.getOrNull()
    }

    /**
     * UiAutomator menyimpan salinan pohon layar yang bisa basi setelah fokus Compose berpindah.
     * Tanpa ini, test membaca fokus lama dan gagal walaupun aplikasi sudah benar.
     */
    private fun clearAccessibilityCache() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            instrumentation.uiAutomation.clearCache()
        }
    }

    private fun describeFocus(): String =
        "paket di depan=${device.currentPackageName}, fokus=${focusedTag() ?: "tidak ada"}"

    private companion object {
        const val TIMEOUT_MS = 10_000L
        const val POLL_MS = 100L
        const val ANIMATION_MS = 700L
    }
}
