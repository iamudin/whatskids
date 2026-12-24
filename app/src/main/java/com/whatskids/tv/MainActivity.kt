package com.whatskids.tv

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.whatskids.tv.core.designsystem.theme.WhatsKidsTheme
import com.whatskids.tv.core.navigation.WhatsKidsNavHost
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val container by lazy { (application as WhatsKidsApplication).container }

    /**
     * Antarmuka selalu berbahasa Indonesia, apa pun bahasa perangkatnya.
     * Pilihan bahasa antarmuka menyusul di Parent Mode (Phase 8).
     */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        val override = Configuration().apply {
            fontScale = 0f // 0 berarti tetap mengikuti ukuran huruf perangkat
            setLocale(Locale.forLanguageTag(DEFAULT_LANGUAGE_TAG))
        }
        applyOverrideConfiguration(override)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WhatsKidsTheme {
                WhatsKidsNavHost(container = container)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        container.sync?.request()
    }

    /** Kemajuan terakhir ikut tersalin sebelum aplikasi ditinggalkan. */
    override fun onStop() {
        container.sync?.request()
        super.onStop()
    }

    private companion object {
        const val DEFAULT_LANGUAGE_TAG = "id"
    }
}
