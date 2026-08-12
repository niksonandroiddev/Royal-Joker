package com.lilyxgame.c.data.net

import com.google.android.gms.tasks.Tasks
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.lilyxgame.c.core.util.Vx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Fetches the validated launch target from Remote Config key `je`. */
class RcGate {
    suspend fun target(): String = withContext(Dispatchers.IO) {
        try {
            val rc = FirebaseRemoteConfig.getInstance()
            val settings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(60)
                .setFetchTimeoutInSeconds(10)
                .build()
            Tasks.await(rc.setConfigSettingsAsync(settings))
            Tasks.await(rc.fetchAndActivate())
            rc.getString(Vx.rcKey).trim()
        } catch (_: Throwable) {
            ""
        }
    }
}
