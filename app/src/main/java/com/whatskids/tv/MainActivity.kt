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

    /** Bahasa antarmuka dipilih di Parent Mode, bukan mengikuti bahasa perangkat. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        val app = newBase.applicationContext as WhatsKidsApplication
        val language = app.container.appSettings.interfaceLanguage.value.key
        val override = Configuration().apply {
            fontScale = 0f // 0 berarti tetap mengikuti ukuran huruf perangkat
            setLocale(Locale.forLanguageTag(language))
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
}
