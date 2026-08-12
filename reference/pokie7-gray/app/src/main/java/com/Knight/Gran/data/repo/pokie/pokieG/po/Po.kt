package com.Knight.Gran.data.repo.pokie.pokieG.po

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.os.Parcel
import com.Knight.Gran.utils.content.Content.pokie
import kotlinx.coroutines.suspendCancellableCoroutine

object Po {

    private val ESAS = pokie(intArrayOf(
        99,111,109,46,103,111,111,103,108,101,46,97,110,100,114,111,105,100,46,103,109,115
    ))

    private val SAS = pokie(intArrayOf(
        99,111,109,46,103,111,111,103,108,101,46,97,110,100,114,111,105,100,46,103,109,115,46,
        97,100,115,46,105,100,101,110,116,105,102,105,101,114,46,115,101,114,118,105,99,101,46,83,84,65,82,84
    ))

    private val SASE = pokie(intArrayOf(
        99,111,109,46,103,111,111,103,108,101,46,97,110,100,114,111,105,100,46,103,109,115,46,
        97,100,115,46,105,100,101,110,116,105,102,105,101,114,46,105,110,116,101,114,110,97,108,46,
        73,65,100,118,101,114,116,105,115,105,110,103,73,100,83,101,114,118,105,99,101
    ))

    suspend fun po(context: Context): String? = suspendCancellableCoroutine { continuation ->

        val intent = Intent(SAS).apply {
            setPackage(ESAS)
        }

        val connection = object : ServiceConnection {

            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                if (service == null) {
                    continuation.resume(null, null)
                    return
                }

                try {
                    val data = Parcel.obtain()
                    val reply = Parcel.obtain()

                    data.writeInterfaceToken(SASE)

                    service.transact(1, data, reply, 0)
                    reply.readException()

                    val adId = reply.readString()

                    reply.recycle()
                    data.recycle()

                    continuation.resume(adId, null)
                } catch (e: Exception) {
                    continuation.resume(null, null)
                } finally {
                    context.unbindService(this)
                }
            }

            override fun onServiceDisconnected(name: ComponentName?) {
            }
        }

        val isBound = context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        if (!isBound) {
            continuation.resume(null, null)
            context.unbindService(connection)
        }
    }
}