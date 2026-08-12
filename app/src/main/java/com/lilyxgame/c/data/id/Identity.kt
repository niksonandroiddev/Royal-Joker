package com.lilyxgame.c.data.id

import android.content.Context
import com.appsflyer.AppsFlyerLib
import com.lilyxgame.c.data.store.Hb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Resolves the single identity value reused across the POST field, the WebView
 * target query parameter, and OneSignal login. Prefers the AppsFlyer UID; falls
 * back to any previously persisted value so all three consumers stay aligned.
 */
class Identity(
    private val context: Context,
    private val store: Hb
) {
    suspend fun resolve(): String = withContext(Dispatchers.IO) {
        val stored = store.identityOrNull().orEmpty()
        var current = readUid()
        var attempt = 0
        while (current.isBlank() && attempt < 6) {
            delay(250L)
            current = readUid()
            attempt++
        }
        if (current.isNotBlank()) {
            if (current != stored) store.identity(current)
            current
        } else {
            stored
        }
    }

    private fun readUid(): String = runCatching {
        AppsFlyerLib.getInstance().getAppsFlyerUID(context)
    }.getOrNull().orEmpty()
}
