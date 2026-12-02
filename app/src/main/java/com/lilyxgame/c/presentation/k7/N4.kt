package com.lilyxgame.c.presentation.k7

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import com.lilyxgame.c.core.n2.P9
import java.util.Locale

private val Vx = P9

class N4 {

    private val nativeHosts by lazy {
        setOf(
            Vx.hWaMe, Vx.hWaApi, Vx.hViber, Vx.hDiia, Vx.hIdGov, Vx.hDiiaGov,
            Vx.hFb, Vx.hMFb, Vx.hIg
        )
    }

    fun a(context: Context, rawUrl: String, ownHost: String?): Boolean {
        val url = rawUrl.trim()
        if (url.isEmpty() || url.lowercase(Locale.US).startsWith(Vx.blank)) return false

        val host = url.o()?.p().orEmpty()
        if (b(url)) return false
        if (host == Vx.hTelegramOauth) return false
        if (host == Vx.hTme || host == Vx.hTelegramMe || host == Vx.hTelegramDog) {
            return b(context, url, Vx.tgPkg)
        }
        if (host == Vx.hOnelink) {
            return g(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
        if (url.q()) {
            f(context, Vx.pkgSkrill) || c(context, Vx.pkgSkrill)
            return true
        }
        if (url.i(ownHost)) return false

        d(context, url)
        return true
    }

    fun b(rawUrl: String): Boolean {
        val host = rawUrl.trim().o()?.p() ?: return false
        return host == Vx.hGoogle || host.endsWith(".${Vx.hGoogle}")
    }

    fun c(rawUrl: String): Boolean = rawUrl.o()?.scheme?.let {
        it.equals(Vx.http, true) || it.equals(Vx.https, true)
    } == true

    private fun d(context: Context, url: String) {
        val pkg = url.n()
        when {
            url.startsWith(Vx.mailto, true) ->
                g(context, Intent(Intent.ACTION_SENDTO, Uri.parse(url)))
            url.startsWith(Vx.tel, true) ->
                g(context, Intent(Intent.ACTION_DIAL, Uri.parse(url)))
            url.startsWith(Vx.intentP, true) || url.contains(Vx.intentM, true) ->
                e(context, url)
            pkg != null -> h(context, url, pkg)
            url.j() -> k(context, url)
            else -> l(context, url)
        }
    }

    private fun e(context: Context, rawUrl: String) {
        try {
            val intent = Intent.parseUri(rawUrl, Intent.URI_INTENT_SCHEME).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                component = null
                selector = null
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (g(context, intent)) return

            val pkg = intent.`package`
            if (pkg == Vx.pkgPaytm || pkg == Vx.pkgPhonePe) {
                if (!f(context, pkg)) c(context, pkg)
                return
            }

            val fallback = intent.getStringExtra(Vx.browserFallback)
            when {
                !fallback.isNullOrEmpty() -> {
                    val fallbackPkg = fallback.n()
                    when {
                        fallbackPkg != null -> h(context, fallback, fallbackPkg)
                        fallback.j() -> k(context, fallback)
                        else -> l(context, fallback)
                    }
                }
                !pkg.isNullOrEmpty() -> if (!f(context, pkg)) c(context, pkg)
            }
        } catch (_: Throwable) {
        }
    }

    private fun h(context: Context, url: String, pkg: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            setPackage(pkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (g(context, intent)) return
        if (f(context, pkg)) return
        c(context, pkg)
    }

    private fun b(context: Context, url: String, pkg: String): Boolean {
        val uri = Uri.parse(url)
        return g(
            context,
            Intent(Intent.ACTION_VIEW, uri).setPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ) || g(context, Intent(Intent.ACTION_VIEW, uri))
    }

    private fun c(context: Context, pkg: String?): Boolean {
        if (pkg.isNullOrEmpty()) return true
        return g(context, Intent(Intent.ACTION_VIEW, Uri.parse(Vx.market + pkg))) ||
            g(context, Intent(Intent.ACTION_VIEW, Uri.parse(Vx.play + pkg)))
    }

    private fun k(context: Context, url: String): Boolean {
        val intent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .setShareState(CustomTabsIntent.SHARE_STATE_OFF)
            .build().intent.apply { data = Uri.parse(url) }
        val activity = context.r()
        return try {
            if (activity != null) {
                intent.flags = intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK.inv()
                activity.startActivity(intent)
            } else {
                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            true
        } catch (_: Throwable) {
            g(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    private fun l(context: Context, url: String): Boolean {
        if (g(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))) return true
        return url.n()?.let { c(context, it) } ?: false
    }

    private fun f(context: Context, pkg: String): Boolean = g(
        context,
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(pkg)
    )

    private fun g(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: Throwable) {
        false
    }

    private fun String.o(): Uri? = runCatching { Uri.parse(this) }.getOrNull()

    private fun Uri.p(): String? =
        host?.lowercase(Locale.US)?.removePrefix(Vx.www)

    private fun String.j(): Boolean = o()?.scheme?.let {
        it.equals(Vx.http, true) || it.equals(Vx.https, true)
    } == true

    private fun String.i(ownHost: String?): Boolean {
        val uri = o() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.US).orEmpty()
        if (scheme != Vx.http && scheme != Vx.https) return false
        return !uri.m(ownHost)
    }

    private fun Uri.m(ownHost: String?): Boolean {
        val host = p()
        val haystack = buildString {
            append(host.orEmpty())
            append(path.orEmpty())
            append(query.orEmpty())
            append(fragment.orEmpty())
        }.lowercase(Locale.US)

        if (host != null && (host in nativeHosts || host == Vx.hGoogle ||
                host.endsWith(".${Vx.hGoogle}"))) return true

        if (!ownHost.isNullOrBlank() &&
            (host == ownHost || host?.endsWith(".$ownHost") == true)) return false

        if (host == Vx.hBetify || host?.endsWith(".${Vx.hBetify}") == true ||
            host == Vx.hBetifyAlt || host?.endsWith(".${Vx.hBetifyAlt}") == true) return false

        return listOf(
            Vx.tCashier, Vx.tCheckout, Vx.tDeposit, Vx.tPayment, Vx.tGooglePay,
            Vx.tGPay, Vx.tWallet, Vx.tTelegram, Vx.tWhatsApp, Vx.tViber,
            Vx.tDiia, Vx.paytm, Vx.phonePe, Vx.phonePeHost
        ).any(haystack::contains)
    }

    private fun String.n(): String? {
        val uri = o()
        val scheme = uri?.scheme?.lowercase(Locale.US).orEmpty()
        val host = uri?.p().orEmpty()
        return when {
            Vx.paytm in scheme || Vx.paytmMp in scheme || Vx.paytm in host -> Vx.pkgPaytm
            Vx.phonePe in scheme || Vx.phonePe in host || Vx.phonePeHost in host -> Vx.pkgPhonePe
            Vx.tDiia in scheme || host == Vx.hDiia || host == Vx.hIdGov || host == Vx.hDiiaGov -> Vx.pkgDiia
            Vx.tWhatsApp in scheme || host == Vx.hWaMe || host == Vx.hWaApi -> Vx.pkgWa
            Vx.tTelegram in scheme || host == Vx.hTme || host == Vx.hTelegramMe || host == Vx.hTelegramDog -> Vx.tgPkg
            Vx.tViber in scheme || host == Vx.hViber -> Vx.pkgViber
            host == Vx.hFb || host == Vx.hMFb -> Vx.pkgFb
            host == Vx.hIg || host == Vx.hWIg -> Vx.pkgIg
            host == Vx.hTt -> Vx.pkgTt
            else -> null
        }
    }

    private fun String.q(): Boolean {
        val uri = o() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.US).orEmpty()
        val host = uri.p().orEmpty()
        val id = runCatching { uri.getQueryParameter(Vx.idParam) }.getOrNull()
        return id == Vx.pkgSkrill &&
            (scheme == Vx.market.substringBefore(':') || host == Vx.hPlay)
    }

    private fun Context.r(): Activity? {
        var current: Context? = this
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return current as? Activity
    }
}
