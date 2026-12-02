package com.lilyxgame.c.presentation.k7

import android.content.Context
import android.net.Uri
import java.io.IOException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lilyxgame.c.data.u6.D4
import com.lilyxgame.c.core.n2.P9
import com.onesignal.OneSignal
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference

class W2(context: Context, private val store: D4) : ViewModel() {

    private val appContext = context.applicationContext

    private enum class Phase { OPEN, CUTOFF, ACCEPTED }

    private val phase = AtomicReference(Phase.OPEN)
    private var initialLoadUrl: String? = null
    private var currentUrl: String? = null
    private var loginFired = false

    fun beginLoad(url: String) {
        if (phase.get() == Phase.OPEN && initialLoadUrl == null) initialLoadUrl = url
    }

    fun onMainStarted(url: String?) {
        currentUrl = url
    }

    fun b(status: Int, mainFrame: Boolean, onFallback: () -> Unit): Boolean {
        val shouldCut = mainFrame && status == 403
        return q(shouldCut, onFallback)
    }

    fun onMainFinished(url: String?, liveUrl: String?, onReady: () -> Unit) {
        if (phase.get() != Phase.OPEN || url == null) return
        val initial = initialLoadUrl ?: return
        if (url == initial || url != currentUrl || url != liveUrl) return
        val uri = Uri.parse(url)
        if (!uri.scheme.equals(P9.https, ignoreCase = true) ||
            uri.host.isNullOrBlank() || uri.userInfo != null) return
        if (!phase.compareAndSet(Phase.OPEN, Phase.ACCEPTED)) return
        onReady()
        viewModelScope.launch {
            try {
                store.d(url)
            } catch (_: IOException) {
            }
        }
    }

    fun f() {
        if (phase.get() != Phase.ACCEPTED || loginFired) return
        loginFired = true
        viewModelScope.launch {
            val id = store.i()
            runCatching {
                OneSignal.initWithContext(appContext, P9.a0)
                if (!id.isNullOrBlank()) OneSignal.login(id)
            }
        }
    }

    private fun q(shouldCut: Boolean, onFallback: () -> Unit): Boolean {
        if (!shouldCut || !phase.compareAndSet(Phase.OPEN, Phase.CUTOFF)) return false
        viewModelScope.launch {
            try {
                store.e()
            } catch (_: IOException) {
            }
            onFallback()
        }
        return true
    }

}
