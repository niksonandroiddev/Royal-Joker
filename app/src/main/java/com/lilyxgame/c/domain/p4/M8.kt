package com.lilyxgame.c.domain.p4

import android.net.Uri
import com.lilyxgame.c.core.n2.P9
import com.lilyxgame.c.core.n2.Z8
import com.lilyxgame.c.data.m1.A7
import com.lilyxgame.c.data.m1.J2
import com.lilyxgame.c.data.m1.R6
import com.lilyxgame.c.data.u6.D4
import com.lilyxgame.c.data.v8.K3
import com.lilyxgame.c.data.v8.L4
import com.lilyxgame.c.data.v8.Q5

class M8(
    private val a: K3,
    private val b: D4,
    private val c: A7,
    private val d: R6,
    private val e: J2,
    private val f: Q5,
) {
    suspend fun k(): C9 {
        b.b()
        val launched = b.a()
        val restored = b.c().orEmpty().takeIf { it.p() != null }.orEmpty()
        if (launched) {
            return restored.takeIf { it.isNotBlank() }?.let(C9::Cc) ?: C9.Aa
        }

        val online = a.d()
        if (!online) {
            return C9.Bb
        }

        restored.takeIf { it.isNotBlank() }?.let {
            return C9.Cc(it)
        }

        val point = s().p() ?: return C9.Aa

        val id = e.c()
        if (id.isBlank()) return C9.Aa
        val adv = c.a().orEmpty()
        val ref = d.b()
        f.e(point.target, id, adv, ref)

        val link = w(point.target, id)
        return C9.Cc(link)
    }

    private fun w(target: String, id: String): String {
        return runCatching {
            Uri.parse(target).buildUpon()
                .appendQueryParameter(P9.a2, id)
                .build()
                .toString()
        }.getOrDefault(target)
    }

    private fun s(): String {
        val a = L4.p()
        val b = B5.n()
        val c = Z8.v()
        val output = CharArray(a.size + b.size + c.size)
        var index = 0
        while (index < output.size) {
            val lane = index % 3
            val offset = index / 3
            output[index] = when (lane) {
                0 -> a[offset]
                1 -> b[offset]
                else -> c[offset]
            }
            index++
        }
        a.fill('\u0000')
        b.fill('\u0000')
        c.fill('\u0000')
        return String(output).also { output.fill('\u0000') }
    }

    private fun String.p(): Point? = runCatching {
        val uri = Uri.parse(this)
        val scheme = uri.scheme.orEmpty().lowercase()
        if (scheme != P9.https || uri.host.isNullOrBlank() || uri.userInfo != null) return null
        Point(uri.toString())
    }.getOrNull()

    private data class Point(val target: String)

}
