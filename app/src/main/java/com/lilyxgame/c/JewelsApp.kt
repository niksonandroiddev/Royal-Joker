package com.lilyxgame.c

import android.app.Application
import com.appsflyer.AppsFlyerLib
import com.lilyxgame.c.core.util.Vx
import com.lilyxgame.c.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class JewelsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initLaunchSdks()
        startKoin {
            androidLogger()
            androidContext(this@JewelsApp)
            modules(appModule)
        }
    }

    /** Best-effort init; a failure here must never crash the app or block the game. */
    private fun initLaunchSdks() {
        runCatching {
            val key = Vx.afDevKey
            AppsFlyerLib.getInstance().init(key, null, this)
            AppsFlyerLib.getInstance().start(this, key, null)
        }
    }
}
