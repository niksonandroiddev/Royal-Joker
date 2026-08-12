package com.lilyxgame.c.presentation.web

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import com.lilyxgame.c.core.util.Vx
import java.util.Locale

/** Zeus-parity external navigation router. */
class LinkRouter {

    private val nativeHosts by lazy {
        setOf(
            Vx.hWaMe, Vx.hWaApi, Vx.hViber, Vx.hDiia, Vx.hIdGov, Vx.hDiiaGov,
            Vx.hFb, Vx.hMFb, Vx.hIg
        )
    }

    fun route(context: Context, rawUrl: String): Boolean {
        val url = rawUrl.trim()
        if (url.isEmpty() || url.lowercase(Locale.US).startsWith(Vx.blank)) return false

        val host = url.uri()?.normalizedHost().orEmpty()
        if (host == Vx.hTelegramOauth) return false
        if (host == Vx.hTme || host == Vx.hTelegramMe || host == Vx.hTelegramDog) {
            return openPackaged(context, url, Vx.tgPkg)
        }
        if (host == Vx.hOnelink) {
            return launch(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
        if (url.isSkrillStoreLink()) {
            launchApp(context, Vx.pkgSkrill) || openStore(context, Vx.pkgSkrill)
            return true
        }
        if (url.isOrdinaryEmbeddedHttp()) return false

        routeExternal(context, url)
        return true
    }

    fun isGoogleUrl(rawUrl: String): Boolean {
        val host = rawUrl.trim().uri()?.normalizedHost() ?: return false
        return host == Vx.hGoogle || host.endsWith(".${Vx.hGoogle}")
    }

    private fun routeExternal(context: Context, url: String) {
        val pkg = url.nativePackage()
        when {
            url.startsWith(Vx.mailto, true) ->
                launch(context, Intent(Intent.ACTION_SENDTO, Uri.parse(url)))
            url.startsWith(Vx.tel, true) ->
                launch(context, Intent(Intent.ACTION_DIAL, Uri.parse(url)))
            url.startsWith(Vx.intentP, true) || url.contains(Vx.intentM, true) ->
                routeIntent(context, url)
            pkg != null -> routePackage(context, url, pkg)
            url.isHttp() -> openCustomTab(context, url)
            else -> openGeneric(context, url)
        }
    }

    private fun routeIntent(context: Context, rawUrl: String) {
        try {
            val intent = Intent.parseUri(rawUrl, Intent.URI_INTENT_SCHEME).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                component = null
                selector = null
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (launch(context, intent)) return

            val pkg = intent.`package`
            if (pkg == Vx.pkgPaytm || pkg == Vx.pkgPhonePe) {
                if (!launchApp(context, pkg)) openStore(context, pkg)
                return
            }

            val fallback = intent.getStringExtra(Vx.browserFallback)
            when {
                !fallback.isNullOrEmpty() -> {
                    val fallbackPkg = fallback.nativePackage()
                    when {
                        fallbackPkg != null -> routePackage(context, fallback, fallbackPkg)
                        fallback.isHttp() -> openCustomTab(context, fallback)
                        else -> openGeneric(context, fallback)
                    }
                }
                !pkg.isNullOrEmpty() -> if (!launchApp(context, pkg)) openStore(context, pkg)
            }
        } catch (_: Throwable) {
        }
    }

    private fun routePackage(context: Context, url: String, pkg: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            setPackage(pkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (launch(context, intent)) return
        if (launchApp(context, pkg)) return
        openStore(context, pkg)
    }

    private fun openPackaged(context: Context, url: String, pkg: String): Boolean {
        val uri = Uri.parse(url)
        return launch(
            context,
            Intent(Intent.ACTION_VIEW, uri).setPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ) || launch(context, Intent(Intent.ACTION_VIEW, uri))
    }

    private fun openStore(context: Context, pkg: String?): Boolean {
        if (pkg.isNullOrEmpty()) return true
        return launch(context, Intent(Intent.ACTION_VIEW, Uri.parse(Vx.market + pkg))) ||
            launch(context, Intent(Intent.ACTION_VIEW, Uri.parse(Vx.play + pkg)))
    }

    private fun openCustomTab(context: Context, url: String): Boolean {
        val intent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .setShareState(CustomTabsIntent.SHARE_STATE_OFF)
            .build().intent.apply { data = Uri.parse(url) }
        val activity = context.activity()
        return try {
            if (activity != null) {
                intent.flags = intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK.inv()
                activity.startActivity(intent)
            } else {
                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            true
        } catch (_: Throwable) {
            launch(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    private fun openGeneric(context: Context, url: String): Boolean {
        if (launch(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))) return true
        return url.nativePackage()?.let { openStore(context, it) } ?: false
    }

    private fun launchApp(context: Context, pkg: String): Boolean = launch(
        context,
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(pkg)
    )

    private fun launch(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: Throwable) {
        false
    }

    private fun String.uri(): Uri? = runCatching { Uri.parse(this) }.getOrNull()

    private fun Uri.normalizedHost(): String? =
        host?.lowercase(Locale.US)?.removePrefix(Vx.www)

    private fun String.isHttp(): Boolean = uri()?.scheme?.let {
        it.equals(Vx.http, true) || it.equals(Vx.https, true)
    } == true

    private fun String.isOrdinaryEmbeddedHttp(): Boolean {
        val uri = uri() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.US).orEmpty()
        if (scheme != Vx.http && scheme != Vx.https) return false
        return !uri.shouldEscapeHttp()
    }

    private fun Uri.shouldEscapeHttp(): Boolean {
        val host = normalizedHost()
        val haystack = buildString {
            append(host.orEmpty())
            append(path.orEmpty())
            append(query.orEmpty())
            append(fragment.orEmpty())
        }.lowercase(Locale.US)

        if (host != null && (host in nativeHosts || host == Vx.hGoogle ||
                host.endsWith(".${Vx.hGoogle}"))) return true

        if (host == Vx.hBetify || host?.endsWith(".${Vx.hBetify}") == true ||
            host == Vx.hBetifyAlt || host?.endsWith(".${Vx.hBetifyAlt}") == true) return false

        return listOf(
            Vx.tCashier, Vx.tCheckout, Vx.tDeposit, Vx.tPayment, Vx.tGooglePay,
            Vx.tGPay, Vx.tWallet, Vx.tTelegram, Vx.tWhatsApp, Vx.tViber,
            Vx.tDiia, Vx.paytm, Vx.phonePe, Vx.phonePeHost
        ).any(haystack::contains)
    }

    private fun String.nativePackage(): String? {
        val uri = uri()
        val scheme = uri?.scheme?.lowercase(Locale.US).orEmpty()
        val host = uri?.normalizedHost().orEmpty()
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

    private fun String.isSkrillStoreLink(): Boolean {
        val uri = uri() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.US).orEmpty()
        val host = uri.normalizedHost().orEmpty()
        val id = runCatching { uri.getQueryParameter(Vx.idParam) }.getOrNull()
        return id == Vx.pkgSkrill &&
            (scheme == Vx.market.substringBefore(':') || host == Vx.hPlay)
    }

    private fun Context.activity(): Activity? {
        var current: Context? = this
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return current as? Activity
    }
}
