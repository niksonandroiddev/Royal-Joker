package com.lilyxgame.c

import android.app.Application
import com.appsflyer.AppsFlyerLib
import com.lilyxgame.c.core.n2.P9
import com.lilyxgame.c.di.appModule
import com.onesignal.OneSignal
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class JewelsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        q()
        startKoin {
            androidContext(this@JewelsApp)
            modules(appModule)
        }
    }

    private fun q() {
        runCatching {
            val key = P9.a1
            AppsFlyerLib.getInstance().init(key, null, this)
            AppsFlyerLib.getInstance().start(this)
        }
        runCatching { OneSignal.initWithContext(this, P9.a0) }
    }
}
