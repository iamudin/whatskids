package com.whatskids.tv

import android.util.Log
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FocusDiagnosticTest {
    private val ins = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(ins)

    @Test fun diagnose() {
        repeat(3) { n ->
            run("default#$n") {}
            run("touch=false#$n") { ins.setInTouchMode(false) }
            run("touch=true#$n") { ins.setInTouchMode(true) }
        }
    }

    private fun run(label: String, setup: () -> Unit) {
        setup()
        ActivityScenario.launch(MainActivity::class.java).use { sc ->
            device.wait(Until.hasObject(By.res("section_card_learning")), 10_000)
            Thread.sleep(1500)
            log(sc, "$label awal")
            repeat(4) { i -> device.pressDPadRight(); Thread.sleep(1000); log(sc, "$label kanan${i + 1}") }
        }
    }

    private fun log(sc: ActivityScenario<MainActivity>, label: String) {
        var info = ""
        sc.onActivity {
            val v = it.window.decorView
            info = "touch=${v.isInTouchMode} winFocus=${v.hasWindowFocus()} view=${it.currentFocus?.javaClass?.simpleName}"
        }
        Log.i("WKDIAG", "$label: ${device.findObject(By.focused(true))?.resourceName} $info")
    }
}
