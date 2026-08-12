package com.lilyxgame.c.data.id

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.os.Parcel
import com.lilyxgame.c.core.util.Vx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** Reads the Play Install Referrer through the same direct Binder flow as Zeus. */
class ReferrerProvider(context: Context) {

    private val app = context.applicationContext

    suspend fun read(): String = withContext(Dispatchers.IO) {
        try {
            ServiceBridge.bind(
                context = app,
                action = Vx.refAction,
                packageName = Vx.vendingPkg,
                timeoutMs = 4_500L
            ) { binder -> transact(binder) }
        } catch (_: Throwable) {
            ""
        }
    }

    private fun transact(binder: IBinder): String {
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        return try {
            val request = Bundle().apply {
                putString(Vx.refPkgNameKey, app.packageName)
            }
            data.writeInterfaceToken(Vx.refDesc)
            data.writeInt(1)
            request.writeToParcel(data, 0)
            binder.transact(IBinder.FIRST_CALL_TRANSACTION, data, reply, 0)
            reply.readException()
            val response = if (reply.readInt() != 0) {
                Bundle.CREATOR.createFromParcel(reply)
            } else {
                null
            }
            response?.getString(Vx.refResultKey).orEmpty()
        } finally {
            reply.recycle()
            data.recycle()
        }
    }
}

/** Binds, waits for the service callback, invokes [block], and always unbinds. */
internal object ServiceBridge {
    fun bind(
        context: Context,
        action: String,
        packageName: String,
        timeoutMs: Long,
        block: (IBinder) -> String
    ): String {
        val latch = CountDownLatch(1)
        val binder = AtomicReference<IBinder?>(null)
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                binder.set(service)
                latch.countDown()
            }

            override fun onServiceDisconnected(name: ComponentName?) = Unit

            override fun onNullBinding(name: ComponentName?) {
                latch.countDown()
            }
        }

        val app = context.applicationContext
        val bound = try {
            app.bindService(
                Intent(action).setPackage(packageName),
                connection,
                Context.BIND_AUTO_CREATE
            )
        } catch (_: Throwable) {
            false
        }

        if (!bound) {
            runCatching { app.unbindService(connection) }
            return ""
        }

        return try {
            if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) return ""
            val service = binder.get() ?: return ""
            block(service)
        } catch (_: Throwable) {
            ""
        } finally {
            runCatching { app.unbindService(connection) }
        }
    }
}
