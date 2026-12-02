package com.lilyxgame.c.data.v8

import com.lilyxgame.c.core.n2.P9
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class Q5 {

    suspend fun e(a: String, b: String, c: String, d: String): Boolean = withContext(Dispatchers.IO) {
        var e: HttpURLConnection? = null
        try {
            val f = JSONObject()
                .put(P9.a2, b)
                .put(P9.a3, c)
                .put(P9.a4, d)
                .toString()

            e = (URL(a).openConnection() as HttpURLConnection).apply {
                requestMethod = P9.x0
                connectTimeout = 8_000
                readTimeout = 8_000
                doOutput = true
                setRequestProperty(P9.a5, P9.a6)
            }
            e.outputStream.use { it.write(f.toByteArray(Charsets.UTF_8)) }
            val g = e.responseCode
            g in 200..299
        } catch (_: Throwable) {
            false
        } finally {
            try {
                e?.disconnect()
            } catch (_: Throwable) {
            }
        }
    }

}
