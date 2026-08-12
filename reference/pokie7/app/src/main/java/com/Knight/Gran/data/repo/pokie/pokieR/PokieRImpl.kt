package com.Knight.Gran.data.repo.pokie.pokieR

import android.content.Context
import com.Knight.Gran.data.repo.pokie.pokieR.kie.KieClient
import com.Knight.Gran.data.repo.pokie.pokieR.kie.KieStateListener
import com.Knight.Gran.utils.content.Content.pokie
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class PokieRImpl(private val context: Context) : PokieR {
    override suspend fun get(): String = withContext(Dispatchers.IO) {
        val kieClient = KieClient.newBuilder(context).build()
        val def = CompletableDeferred<String>()
        val fallback = pokie(intArrayOf(110, 117, 108, 108))

        val stateListener = object : KieStateListener {
            override fun onInstallReferrerSetupFinished(status: Int) {
                when (status) {
                    KieClient.InstallReferrerResponse.OK -> {
                        val kie = runCatching {
                            kieClient.installReferrer.installReferrer
                        }.getOrNull().toString()
                        if (!def.isCompleted) def.complete(kie)
                    }

                    else -> if (!def.isCompleted) def.complete(fallback)
                }
            }

            override fun onInstallReferrerServiceDisconnected() {
                if (!def.isCompleted) def.complete(fallback)
            }
        }

        runCatching {
            kieClient.startConnection(stateListener)
        }.onFailure {
            if (!def.isCompleted) def.complete(fallback)
        }

        try {
            withTimeoutOrNull(4500L) { def.await() } ?: fallback
        } finally {
            if (kieClient.isReady) {
                kieClient.endConnection()
            }
        }
    }
}
