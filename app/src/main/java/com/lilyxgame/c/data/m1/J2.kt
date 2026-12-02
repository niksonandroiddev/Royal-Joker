package com.lilyxgame.c.data.m1

import android.content.Context
import com.appsflyer.AppsFlyerLib
import com.lilyxgame.c.data.u6.D4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class J2(
    private val context: Context,
    private val store: D4
) {
    suspend fun c(): String = withContext(Dispatchers.IO) {
        val stored = store.i().orEmpty()
        var current = q()
        var attempt = 0
        while (current.isBlank() && attempt < 6) {
            delay(250L)
            current = q()
            attempt++
        }
        if (current.isNotBlank()) {
            if (current != stored) store.h(current)
            current
        } else {
            stored
        }
    }

    private fun q(): String = runCatching {
        AppsFlyerLib.getInstance().getAppsFlyerUID(context)
    }.getOrNull().orEmpty()
}
