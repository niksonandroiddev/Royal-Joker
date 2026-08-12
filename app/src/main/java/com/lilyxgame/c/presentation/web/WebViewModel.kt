package com.lilyxgame.c.presentation.web

import android.util.Log
import android.webkit.WebViewClient
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lilyxgame.c.BuildConfig
import com.lilyxgame.c.data.store.Hb
import com.lilyxgame.c.core.util.Vx
import com.onesignal.OneSignal
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Owns the one-shot initial WebView acceptance gate. */
class WebViewModel(context: Context, private val store: Hb) : ViewModel() {

    private val appContext = context.applicationContext

    private var cut = false
    private var committed = false
    private var pendingUrl: String? = null
    private var graceJob: Job? = null
    private var loginFired = false

    fun onHttpError(status: Int, mainFrame: Boolean, onFallback: () -> Unit): Boolean {
        if (BuildConfig.DEBUG) {
            Log.d(LOG_TAG, "HTTP status=$status mainFrame=$mainFrame committed=$committed")
        }
        return cutIf(mainFrame && status == 403, onFallback)
    }

    fun onTransportError(code: Int, mainFrame: Boolean, onFallback: () -> Unit): Boolean {
        if (BuildConfig.DEBUG) {
            Log.d(LOG_TAG, "TRANSPORT code=$code mainFrame=$mainFrame committed=$committed")
        }
        return cutIf(
            mainFrame && (code == WebViewClient.ERROR_CONNECT ||
                code == WebViewClient.ERROR_TIMEOUT),
            onFallback
        )
    }

    fun onTopFinished(url: String): Boolean {
        if (cut || committed || pendingUrl == url) return false
        pendingUrl = url
        return true
    }

    fun onVisual(url: String, onReady: () -> Unit) {
        if (cut || committed || pendingUrl != url) return
        graceJob?.cancel()
        graceJob = viewModelScope.launch {
            delay(GRACE_MS)
            if (cut || committed) return@launch
            committed = true
            pendingUrl = null
            if (store.savedLink().isNullOrBlank()) store.saveLink(url)
            onReady()
        }
    }

    fun login() {
        if (!committed || loginFired) return
        loginFired = true
        viewModelScope.launch {
            val id = store.identityOrNull()
            runCatching {
                OneSignal.initWithContext(appContext, Vx.oneSignalId)
                if (!id.isNullOrBlank()) OneSignal.login(id)
            }
        }
    }

    private fun cutIf(shouldCut: Boolean, onFallback: () -> Unit): Boolean {
        if (!shouldCut || cut || committed) return false
        if (BuildConfig.DEBUG) Log.d(LOG_TAG, "CUTOFF applied")
        cut = true
        graceJob?.cancel()
        viewModelScope.launch {
            store.markFallback()
            onFallback()
        }
        return true
    }

    private companion object {
        const val LOG_TAG = "WEB_TRACE"
        const val GRACE_MS = 2_000L
    }
}
