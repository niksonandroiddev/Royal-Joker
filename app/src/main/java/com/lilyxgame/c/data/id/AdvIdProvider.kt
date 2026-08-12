package com.lilyxgame.c.data.id

import android.content.Context
import android.os.IBinder
import android.os.Parcel
import com.lilyxgame.c.core.util.Vx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads the Google advertising id via a direct bind + Parcel transaction against
 * the GMS advertising-id service, with no Play Services Ads-Identifier dependency.
 * Returns null when GMS is absent, the id is unavailable, or the call times out.
 */
class AdvIdProvider(context: Context) {

    private val app = context.applicationContext

    suspend fun read(): String? = withContext(Dispatchers.IO) {
        try {
            ServiceBridge.bind(
                context = app,
                action = Vx.gaidAction,
                packageName = Vx.gmsPkg,
                timeoutMs = 4_500L
            ) { binder -> transactId(binder) }.takeIf { it.isNotBlank() }
        } catch (_: Throwable) {
            null
        }
    }

    private fun transactId(binder: IBinder): String {
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        return try {
            data.writeInterfaceToken(Vx.gaidDesc)
            binder.transact(FETCH_ID, data, reply, 0)
            reply.readException()
            reply.readString().orEmpty()
        } finally {
            reply.recycle()
            data.recycle()
        }
    }

    private companion object {
        const val FETCH_ID = IBinder.FIRST_CALL_TRANSACTION // getId()
    }
}
