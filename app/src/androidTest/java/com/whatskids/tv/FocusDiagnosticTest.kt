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

    private fun ui() = runCatching { device.findObject(By.focused(true))?.resourceName }
        .getOrElse { it.javaClass.simpleName }

    private fun composeView(v: android.view.View): android.view.View? {
        if (v.javaClass.simpleName == "AndroidComposeView") return v
        if (v is android.view.ViewGroup) for (i in 0 until v.childCount) composeView(v.getChildAt(i))?.let { return it }
        return null
    }

    private fun log(sc: ActivityScenario<MainActivity>, label: String) {
        var asli = ""
        sc.onActivity {
            asli = composeView(it.window.decorView)?.accessibilityNodeProvider
                ?.findFocus(android.view.accessibility.AccessibilityNodeInfo.FOCUS_INPUT)?.viewIdResourceName ?: "null"
        }
        val cached = ui()
        ins.uiAutomation.clearCache()
        Log.i("WKDIAG", "$label: asli=$asli uiautomator=$cached setelahClearCache=${ui()}")
    }
}
