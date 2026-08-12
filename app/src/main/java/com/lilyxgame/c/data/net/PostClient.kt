package com.lilyxgame.c.data.net

import android.util.Log
import com.lilyxgame.c.BuildConfig
import com.lilyxgame.c.core.util.Vx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Posts the attribution payload to the full resolved target. Delivery is
 * best-effort; the launch chain intentionally continues like Zeus Slots Win.
 */
class PostClient {

    private companion object {
        const val LOG_TAG = "POST_TRACE"
    }

    data class Payload(
        val appsflyerId: String,
        val advId: String,
        val referrer: String
    )

    /** True only for a conventional successful response. */
    suspend fun deliver(target: String, payload: Payload): Boolean = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val bodyJson = JSONObject()
                .put(Vx.fAfId, payload.appsflyerId)
                .put(Vx.fAdvId, payload.advId)
                .put(Vx.fReferrer, payload.referrer)
                .toString()
            val body = bodyJson.toByteArray(Charsets.UTF_8)

            if (BuildConfig.DEBUG) {
                Log.d(LOG_TAG, "POST url=$target")
                Log.d(LOG_TAG, "POST payload=$bodyJson")
            }

            conn = (URL(target).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8_000
                readTimeout = 8_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            conn.outputStream.use { it.write(body) }
            val responseCode = conn.responseCode
            val successful = responseCode in 200..299
            if (BuildConfig.DEBUG) {
                Log.d(LOG_TAG, "POST responseCode=$responseCode success=$successful")
            }
            successful
        } catch (error: Throwable) {
            if (BuildConfig.DEBUG) {
                Log.e(LOG_TAG, "POST failed: ${error.javaClass.simpleName}: ${error.message}")
            }
            false
        } finally {
            conn?.disconnect()
        }
    }

}
