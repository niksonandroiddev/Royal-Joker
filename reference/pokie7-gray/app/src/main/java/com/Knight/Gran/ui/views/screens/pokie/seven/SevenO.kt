package com.Knight.Gran.ui.views.screens.pokie.seven

import android.graphics.Bitmap
import android.net.Uri
import android.os.SystemClock
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebView.WebViewTransport
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import com.Knight.Gran.ui.views.screens.pokie.seven.SevenT.setupViewSettings
import com.Knight.Gran.ui.views.screens.pokie.seven.SevenS.handle
import com.Knight.Gran.utils.content.Content.pokie

object SevenO {

    fun setupChromeClient(
        secContext: ComponentActivity,
        fileChooserCallback: (ValueCallback<Array<Uri>>?) -> Unit,
        permissionCallback: (PermissionRequest) -> Unit,
        rise: (WebView) -> Unit,
        fall: (WebView?) -> Unit,
    ): WebChromeClient {
        return object : WebChromeClient() {

            override fun onShowFileChooser(
                view: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                fileChooserCallback(filePathCallback)
                return true
            }

            override fun onPermissionRequest(request: PermissionRequest) {
                permissionCallback(request)
            }

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: android.os.Message?
            ): Boolean {
                if (view == null || resultMsg == null) return false

                val shell = WebView(view.context).apply {
                    setupViewSettings(this)
                    webChromeClient = setupChromeClient(
                        secContext = secContext,
                        fileChooserCallback = fileChooserCallback,
                        permissionCallback = permissionCallback,
                        rise = rise,
                        fall = fall
                    )
                    webViewClient = setupGateClient(
                        secContext = secContext,
                        fall = fall
                    )
                }

                rise(shell)

                val cargo = resultMsg.obj as? WebViewTransport ?: return false
                cargo.webView = shell
                resultMsg.sendToTarget()

                return true
            }

            override fun onCloseWindow(window: WebView?) {
                fall(window)
            }
        }
    }

    fun setupViewClient(
        secContext: ComponentActivity,
        navigateToFirstScreen: () -> Unit,
        navigateToSecondScreen: () -> Unit,
        saveInfo: (String) -> Unit
    ): WebViewClient {
        return object : WebViewClient() {

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)

                val we = view ?: return
                val u = url ?: return
                if (u != we.url) return

                val title = we.title.orEmpty()

                if (
                    title.contains(
                        pokie(
                            intArrayOf(
                                80, 114, 105, 118, 97, 99, 121, 32, 80, 111, 108, 105, 99, 121, 32, 124, 32, 80, 111, 107, 105, 101, 55, 32, 87, 105, 110
                            )
                        ),
                        ignoreCase = true
                    )
                ) {
                    navigateToFirstScreen()
                    return
                }
                saveInfo(u)

                we.postVisualStateCallback(
                    SystemClock.uptimeMillis(),
                    object : WebView.VisualStateCallback() {
                        override fun onComplete(requestId: Long) {
                            navigateToSecondScreen()
                        }
                    }
                )
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val u = request?.url?.toString() ?: return false
                val handled = handle(u, secContext)
                return handled
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: android.webkit.WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
            }
        }
    }

    private fun setupGateClient(
        secContext: ComponentActivity,
        fall: (WebView?) -> Unit
    ): WebViewClient {
        return object : WebViewClient() {
            private var hush: String? = null

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)

                val gate = view ?: return
                val step = url ?: return

                if (step == hush) {
                    hush = null
                    gate.stopLoading()
                    fall(gate)
                    return
                }

                if (handle(step, secContext)) {
                    gate.stopLoading()
                    fall(gate)
                }
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val step = request?.url?.toString() ?: return false
                val done = handle(step, secContext)
                if (done) {
                    hush = step
                    fall(view)
                }
                return done
            }
        }
    }
}
