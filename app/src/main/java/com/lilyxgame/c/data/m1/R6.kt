package com.lilyxgame.c.data.m1

import android.content.Context
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

class R6(context: Context) {
    private val x = context.applicationContext

    suspend fun b(): String = suspendCancellableCoroutine { c ->
        val q = InstallReferrerClient.newBuilder(x).build()
        var z = false
        fun n(v: String) {
            if (z) return
            z = true
            runCatching { q.endConnection() }
            if (c.isActive) c.resume(v)
        }
        try {
            q.startConnection(object : InstallReferrerStateListener {
                override fun onInstallReferrerSetupFinished(responseCode: Int) {
                    val v = try {
                        if (responseCode == InstallReferrerClient.InstallReferrerResponse.OK) {
                            q.installReferrer.installReferrer.orEmpty()
                        } else ""
                    } catch (_: Throwable) {
                        ""
                    }
                    n(v)
                }

                override fun onInstallReferrerServiceDisconnected() = n("")
            })
        } catch (_: Throwable) {
            n("")
        }
        c.invokeOnCancellation { n("") }
    }
}
