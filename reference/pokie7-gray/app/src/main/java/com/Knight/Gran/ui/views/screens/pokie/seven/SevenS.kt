package com.Knight.Gran.ui.views.screens.pokie.seven

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.ValueCallback
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import com.Knight.Gran.utils.content.Content.pokie
import java.util.Locale

object SevenS {

    var photoPath: ValueCallback<Array<Uri>>? = null

    private val brow =
        pokie(intArrayOf(98, 114, 111, 119, 115, 101, 114, 95, 102, 97, 108, 108, 98, 97, 99, 107, 95, 117, 114, 108))

    private val hosts = setOf(
        pokie(intArrayOf(116, 46, 109, 101)),
        pokie(intArrayOf(116, 101, 108, 101, 103, 114, 97, 109, 46, 109, 101)),
        pokie(intArrayOf(116, 101, 108, 101, 103, 114, 97, 109, 46, 100, 111, 103)),
        pokie(intArrayOf(119, 97, 46, 109, 101)),
        pokie(intArrayOf(97, 112, 105, 46, 119, 104, 97, 116, 115, 97, 112, 112, 46, 99, 111, 109)),
        pokie(intArrayOf(105, 110, 118, 105, 116, 101, 46, 118, 105, 98, 101, 114, 46, 99, 111, 109)),
        pokie(intArrayOf(100, 105, 105, 97, 46, 97, 112, 112)),
        pokie(intArrayOf(119, 119, 119, 46, 102, 97, 99, 101, 98, 111, 111, 107, 46, 99, 111, 109)),
        pokie(intArrayOf(109, 46, 102, 97, 99, 101, 98, 111, 111, 107, 46, 99, 111, 109)),
        pokie(intArrayOf(102, 97, 99, 101, 98, 111, 111, 107, 46, 99, 111, 109)),
        pokie(intArrayOf(119, 119, 119, 46, 105, 110, 115, 116, 97, 103, 114, 97, 109, 46, 99, 111, 109)),
        pokie(intArrayOf(105, 110, 115, 116, 97, 103, 114, 97, 109, 46, 99, 111, 109)),
        pokie(intArrayOf(119, 119, 119, 46, 116, 105, 107, 116, 111, 107, 46, 99, 111, 109)),
        pokie(intArrayOf(116, 105, 107, 116, 111, 107, 46, 99, 111, 109))
    )

    private val toka = listOf(
        pokie(intArrayOf(99, 97, 115, 104, 105, 101, 114)),
        pokie(intArrayOf(99, 104, 101, 99, 107, 111, 117, 116)),
        pokie(intArrayOf(100, 101, 112, 111, 115, 105, 116)),
        pokie(intArrayOf(112, 97, 121, 109, 101, 110, 116)),
        pokie(intArrayOf(103, 111, 111, 103, 108, 101, 112, 97, 121)),
        pokie(intArrayOf(103, 112, 97, 121)),
        pokie(intArrayOf(119, 97, 108, 108, 101, 116)),
        pokie(intArrayOf(116, 101, 108, 101, 103, 114, 97, 109)),
        pokie(intArrayOf(119, 104, 97, 116, 115, 97, 112, 112)),
        pokie(intArrayOf(118, 105, 98, 101, 114)),
        pokie(intArrayOf(100, 105, 105, 97))
    )

    fun handle(u: String, secContext: Context): Boolean {
        val shouldStay = u.shouldStay()
        return if (shouldStay) {
            false
        } else {
            launchIntent(u, secContext)
            true
        }
    }

    private fun String.shouldStay(): Boolean {
        if (equals(pokie(intArrayOf(97, 98, 111, 117, 116, 58, 98, 108, 97, 110, 107)), ignoreCase = true)) {
            return true
        }

        val destination = toUriOrNull() ?: return false
        val isHttp = destination.isHttpOrHttps()
        val customTabs = destination.shouldOpenInCustomTabs()
        val result = isHttp && !customTabs
        return result
    }

    private fun launchIntent(u: String, secContext: Context) {
        when {
            u.isMailTo() -> launchActivity(secContext, getMailIntent(u))
            u.isTelephone() -> launchActivity(secContext, getDialIntent(u))
            u.isIntent() -> pars(u, secContext)
            u.isHttpOrHttps() -> openIn(u, secContext)
            else -> launchSchemeIntent(u, secContext)
        }
    }

    private fun pars(u: String, context: Context) {
        val intent = runCatching {
            Intent.parseUri(u, Intent.URI_INTENT_SCHEME).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                component = null
                selector = null
            }
        }.getOrNull()

        if (intent == null) {
            launchSchemeIntent(u, context)
            return
        }

        if (launchActivity(context, intent)) {
            return
        }

        val fall = intent.getStringExtra(brow)
        if (!fall.isNullOrBlank()) {
            if (fall.isHttpOrHttps()) {
                openIn(fall, context)
            } else {
                launchSchemeIntent(fall, context)
            }
            return
        }

        intent.`package`?.let { openInStore(it, context) }
    }

    private fun launchSchemeIntent(u: String, context: Context) {
        val intent = Intent(Intent.ACTION_VIEW, u.toUri())
        if (!launchActivity(context, intent)) {
            packageNameFor(u)?.let { openInStore(it, context) }
        }
    }

    private fun openInStore(packageName: String, secContext: Context) {
        try {
            secContext.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    (pokie(intArrayOf(109, 97, 114, 107, 101, 116, 58, 47, 47, 100, 101, 116, 97, 105, 108, 115, 63, 105, 100, 61)) + packageName).toUri()
                )
            )
        } catch (_: Exception) {
            secContext.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    (pokie(intArrayOf(104, 116, 116, 112, 115, 58, 47, 47, 112, 108, 97, 121, 46, 103, 111, 111, 103, 108, 101, 46, 99, 111, 109, 47, 115, 116, 111, 114, 101, 47, 97, 112, 112, 115, 47, 100, 101, 116, 97, 105, 108, 115, 63, 105, 100, 61)) + packageName).toUri()
                )
            )
        }
    }

    private fun openIn(u: String, context: Context) {
        val tabIntent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .setShareState(CustomTabsIntent.SHARE_STATE_OFF)
            .build()
            .intent
            .apply {
                data = u.toUri()
            }

        if (!launchActivity(context, tabIntent)) {
            launchActivity(context, Intent(Intent.ACTION_VIEW, u.toUri()))
        }
    }

    private fun getMailIntent(u: String) =
        Intent(Intent.ACTION_SENDTO, u.toUri())

    private fun getDialIntent(u: String) =
        Intent(Intent.ACTION_DIAL, u.toUri())

    private fun launchActivity(context: Context, intent: Intent): Boolean {
        val result = runCatching {
            context.startActivity(intent)
        }.isSuccess
        return result
    }

    private fun Uri.shouldOpenInCustomTabs(): Boolean {
        val normalizedHost = normalizedHost()
        val normalizedUrl = buildString {
            append(normalizedHost.orEmpty())
            append(path.orEmpty())
            append(query.orEmpty())
            append(fragment.orEmpty())
        }.lowercase(Locale.US)

        if (normalizedHost != null && normalizedHost in hosts) {
            return true
        }

        val tokenMatch = toka.firstOrNull { token ->
            normalizedUrl.contains(token)
        }
        if (tokenMatch != null) {
            return true
        }
        return false
    }

    private fun Uri.isHttpOrHttps(): Boolean {
        return scheme.equals(pokie(intArrayOf(104, 116, 116, 112)), ignoreCase = true) ||
                scheme.equals(pokie(intArrayOf(104, 116, 116, 112, 115)), ignoreCase = true)
    }

    private fun Uri.normalizedHost(): String? {
        return host
            ?.lowercase(Locale.US)
            ?.removePrefix(pokie(intArrayOf(119, 119, 119, 46)))
    }

    private fun String.toUriOrNull(): Uri? =
        runCatching { toUri() }.getOrNull()

    private fun String.isHttpOrHttps(): Boolean =
        toUriOrNull()?.isHttpOrHttps() == true

    private fun packageNameFor(url: String): String? {
        val normalizedUrl = url.lowercase(Locale.US)
        return when {
            pokie(intArrayOf(100, 105, 105, 97)) in normalizedUrl ->
                pokie(intArrayOf(117, 97, 46, 103, 111, 118, 46, 100, 105, 105, 97, 46, 97, 112, 112))

            pokie(intArrayOf(119, 104, 97, 116, 115, 97, 112, 112)) in normalizedUrl ->
                pokie(intArrayOf(99, 111, 109, 46, 119, 104, 97, 116, 115, 97, 112, 112))

            pokie(intArrayOf(116, 101, 108, 101, 103, 114, 97, 109)) in normalizedUrl ||
                    pokie(intArrayOf(116, 46, 109, 101, 47)) in normalizedUrl ||
                    normalizedUrl.startsWith(pokie(intArrayOf(116, 103, 58, 47, 47))) ->
                pokie(intArrayOf(111, 114, 103, 46, 116, 101, 108, 101, 103, 114, 97, 109, 46, 109, 101, 115, 115, 101, 110, 103, 101, 114))

            pokie(intArrayOf(118, 105, 98, 101, 114)) in normalizedUrl ->
                pokie(intArrayOf(99, 111, 109, 46, 118, 105, 98, 101, 114, 46, 118, 111, 105, 112))

            pokie(intArrayOf(102, 97, 99, 101, 98, 111, 111, 107)) in normalizedUrl ->
                pokie(intArrayOf(99, 111, 109, 46, 102, 97, 99, 101, 98, 111, 111, 107, 46, 107, 97, 116, 97, 110, 97))

            pokie(intArrayOf(105, 110, 115, 116, 97, 103, 114, 97, 109)) in normalizedUrl ->
                pokie(intArrayOf(99, 111, 109, 46, 105, 110, 115, 116, 97, 103, 114, 97, 109, 46, 97, 110, 100, 114, 111, 105, 100))

            pokie(intArrayOf(116, 105, 107, 116, 111, 107)) in normalizedUrl ->
                pokie(intArrayOf(99, 111, 109, 46, 122, 104, 105, 108, 105, 97, 111, 97, 112, 112, 46, 109, 117, 115, 105, 99, 97, 108, 108, 121))

            else -> null
        }
    }

    private fun String.isMailTo() =
        startsWith(pokie(intArrayOf(109, 97, 105, 108, 116, 111, 58)), ignoreCase = true)

    private fun String.isIntent() =
        startsWith(pokie(intArrayOf(105, 110, 116, 101, 110, 116, 58, 47, 47)), ignoreCase = true) ||
                contains(pokie(intArrayOf(35, 73, 110, 116, 101, 110, 116, 59)), ignoreCase = true)

    private fun String.isTelephone() =
        startsWith(pokie(intArrayOf(116, 101, 108, 58)), ignoreCase = true)
}
