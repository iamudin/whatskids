package com.whatskids.tv

import android.app.Application
import com.whatskids.tv.di.AppContainer
import com.whatskids.tv.di.DefaultAppContainer

class WhatsKidsApplication : Application() {

    val container: AppContainer by lazy { DefaultAppContainer(this) }
}
