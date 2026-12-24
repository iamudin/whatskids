package com.whatskids.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.whatskids.tv.core.designsystem.theme.WhatsKidsTheme
import com.whatskids.tv.core.navigation.WhatsKidsNavHost

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as WhatsKidsApplication).container
        setContent {
            WhatsKidsTheme {
                WhatsKidsNavHost(container = container)
            }
        }
    }
}
