package com.lilyxgame.c.data.m1

import android.content.Context
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class A7(context: Context) {
    private val x = context.applicationContext

    suspend fun a(): String = withContext(Dispatchers.IO) {
        try {
            AdvertisingIdClient.getAdvertisingIdInfo(x).id.orEmpty()
        } catch (_: Throwable) {
            ""
        }
    }
}
