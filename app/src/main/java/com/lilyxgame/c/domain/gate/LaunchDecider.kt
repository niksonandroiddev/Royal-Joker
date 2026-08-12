package com.lilyxgame.c.domain.gate

import android.net.Uri
import com.lilyxgame.c.core.util.Vx
import com.lilyxgame.c.data.id.AdvIdProvider
import com.lilyxgame.c.data.id.Identity
import com.lilyxgame.c.data.id.ReferrerProvider
import com.lilyxgame.c.data.net.NetProbe
import com.lilyxgame.c.data.net.PostClient
import com.lilyxgame.c.data.net.RcGate
import com.lilyxgame.c.data.store.Hb

/**
 * Launch decision chain:
 *  1. terminal fallback flag -> local game, or restore its saved link
 *  2. network check          -> offline => [Vt.Bb]
 *  3. saved link             -> [Vt.Cc]
 *  4. fetch/validate RC target and require a real AppsFlyer UID
 *  5. gather providers, send the best-effort POST, save and open WebView
 */
class LaunchDecider(
    private val net: NetProbe,
    private val store: Hb,
    private val rc: RcGate,
    private val advId: AdvIdProvider,
    private val referrer: ReferrerProvider,
    private val identity: Identity,
    private val post: PostClient
) {
    suspend fun decide(): Vt {
        store.prepare()
        val launched = store.launched()
        val restored = store.savedLink().orEmpty()
        if (launched) {
            return restored.takeIf { it.isNotBlank() }?.let(Vt::Cc) ?: Vt.Aa
        }

        if (!net.online()) {
            return Vt.Bb
        }

        // Already routed once: go straight back to the saved offer.
        restored.takeIf { it.isNotBlank() }?.let {
            return Vt.Cc(it)
        }

        val target = rc.target()
        if (!target.validTarget()) {
            return Vt.Aa
        }

        val id = identity.resolve()
        if (id.isBlank()) {
            return Vt.Aa
        }
        val adv = advId.read().orEmpty()
        val ref = referrer.read().orEmpty()

        post.deliver(
            target = target,
            payload = PostClient.Payload(appsflyerId = id, advId = adv, referrer = ref)
        )

        val link = withIdentity(target, id)
        store.saveLink(link)
        return Vt.Cc(link)
    }

    private fun withIdentity(target: String, id: String): String {
        if (id.isBlank()) return target
        return runCatching {
            Uri.parse(target).buildUpon()
                .appendQueryParameter(Vx.fAfId, id)
                .build()
                .toString()
        }.getOrDefault(target)
    }

    private fun String.validTarget(): Boolean = runCatching {
        val uri = Uri.parse(this)
        val scheme = uri.scheme.orEmpty().lowercase()
        uri.host?.isNotBlank() == true && (scheme == Vx.http || scheme == Vx.https)
    }.getOrDefault(false)

}
