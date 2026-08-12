package com.lilyxgame.c.data.net

import com.lilyxgame.c.core.util.Vx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

/** Real reachability probe used by the launch branch. */
class NetProbe {
    suspend fun online(): Boolean = withContext(Dispatchers.IO) {
        try {
            Socket().use { it.connect(InetSocketAddress(Vx.hGoogle, 443), 4_000) }
            true
        } catch (_: Throwable) {
            false
        }
    }
}
