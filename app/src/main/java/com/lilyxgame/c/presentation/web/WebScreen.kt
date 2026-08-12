package com.lilyxgame.c.presentation.web

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Message
import android.os.SystemClock
import android.provider.MediaStore
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lilyxgame.c.core.util.Vx
import com.lilyxgame.c.presentation.entry.EntryContent
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import java.io.File

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebScreen(
    target: String,
    onFallbackToGame: () -> Unit,
    router: LinkRouter = koinInject(),
    viewModel: WebViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var pageReady by remember { mutableStateOf(false) }
    var fallbackFired by remember { mutableStateOf(false) }
    val popups = remember { mutableStateListOf<WebView>() }
    var fileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingPermission by remember { mutableStateOf<PermissionRequest?>(null) }

    val root = remember {
        FrameLayout(context).apply {
            layoutParams = FrameLayout.LayoutParams(MATCH, MATCH)
            setBackgroundColor(Color.WHITE)
        }
    }
    val popupDeck = remember {
        FrameLayout(context).apply {
            layoutParams = FrameLayout.LayoutParams(MATCH, MATCH)
            isVisible = false
            setBackgroundColor(Color.WHITE)
        }
    }
    val mainWeb = remember {
        WebView(context).apply {
            layoutParams = FrameLayout.LayoutParams(MATCH, MATCH)
            setBackgroundColor(Color.WHITE)
        }
    }

    fun attachDeck() {
        if (mainWeb.parent !== root) {
            (mainWeb.parent as? ViewGroup)?.removeView(mainWeb)
            root.addView(mainWeb, 0, FrameLayout.LayoutParams(MATCH, MATCH))
        }
        if (popupDeck.parent !== root) {
            (popupDeck.parent as? ViewGroup)?.removeView(popupDeck)
            root.addView(popupDeck, FrameLayout.LayoutParams(MATCH, MATCH))
        }
    }

    fun resumeTop() {
        val top = popups.lastOrNull() ?: mainWeb
        (listOf(mainWeb) + popups).forEach { web ->
            if (web === top) {
                web.onResume()
                web.resumeTimers()
            } else {
                web.onPause()
                web.pauseTimers()
            }
        }
    }

    fun showPopup(web: WebView) {
        popups.remove(web)
        (web.parent as? ViewGroup)?.removeView(web)
        popupDeck.addView(web, FrameLayout.LayoutParams(MATCH, MATCH))
        popups.add(web)
        popupDeck.isVisible = true
        resumeTop()
    }

    fun closePopup(web: WebView? = popups.lastOrNull()) {
        val current = web ?: return
        popups.remove(current)
        (current.parent as? ViewGroup)?.removeView(current)
        current.stopLoading()
        current.onPause()
        current.destroy()
        popupDeck.isVisible = popups.isNotEmpty()
        resumeTop()
    }

    fun closeAndWake(web: WebView?) {
        if (web == null || web !in popups) return
        runCatching { CookieManager.getInstance().flush() }
        closePopup(web)
        runCatching { mainWeb.evaluateJavascript(Vx.wakeScript, null) }
        runCatching { mainWeb.requestFocus() }
    }

    fun fallbackOnce() {
        if (fallbackFired) return
        fallbackFired = true
        onFallbackToGame()
    }

    val chooserLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val callback = fileCallback
        fileCallback = null
        val data = result.data
        val uris = if (result.resultCode == Activity.RESULT_OK) {
            when {
                data?.data != null -> arrayOf(data.data!!)
                data?.clipData != null -> Array(data.clipData!!.itemCount) { index ->
                    data.clipData!!.getItemAt(index).uri
                }
                cameraUri != null -> arrayOf(cameraUri!!)
                else -> null
            }
        } else null
        callback?.onReceiveValue(uris)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        pendingPermission?.let { if (granted) it.grant(it.resources) else it.deny() }
        pendingPermission = null
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    lateinit var popupCreator: (Message?) -> Unit
    fun chromeClient(): WebChromeClient = object : WebChromeClient() {
        override fun onShowFileChooser(
            webView: WebView,
            filePathCallback: ValueCallback<Array<Uri>>,
            fileChooserParams: FileChooserParams
        ): Boolean {
            fileCallback?.onReceiveValue(null)
            fileCallback = filePathCallback
            val (intent, output) = buildChooserIntent(context)
            cameraUri = output
            return runCatching { chooserLauncher.launch(intent); true }
                .getOrElse { fileCallback = null; false }
        }

        override fun onPermissionRequest(request: PermissionRequest) {
            val needsCamera = request.resources.any {
                it == PermissionRequest.RESOURCE_VIDEO_CAPTURE
            }
            if (needsCamera && ContextCompat.checkSelfPermission(
                    context, Manifest.permission.CAMERA
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                pendingPermission = request
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            } else {
                request.grant(request.resources)
            }
        }

        override fun onCreateWindow(
            view: WebView,
            isDialog: Boolean,
            isUserGesture: Boolean,
            resultMsg: Message?
        ): Boolean {
            popupCreator(resultMsg)
            return true
        }

        override fun onCloseWindow(window: WebView?) {
            closeAndWake(window)
        }
    }

    popupCreator = { message ->
        val transport = message?.obj as? WebView.WebViewTransport
        if (transport != null) {
            val popup = WebView(context).apply {
                setBackgroundColor(Color.WHITE)
                configureWebView(this)
            }
            var lastExternal: String? = null
            var googleSeen = false
            var callbackQueued = false
            popup.webViewClient = object : WebViewClient() {
                private fun scheduleGoogleClose(view: WebView?, url: String?) {
                    val web = view ?: return
                    val value = url ?: return
                    if (!googleSeen || callbackQueued || router.isGoogleUrl(value) || value != web.url) return
                    if (!value.isHttpUrl()) return
                    callbackQueued = true
                    web.postDelayed({ closeAndWake(web) }, 2_000L)
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    val web = view ?: return
                    val value = url ?: return
                    if (router.isGoogleUrl(value)) {
                        googleSeen = true
                        return
                    }
                    if (value == lastExternal) {
                        lastExternal = null
                        web.stopLoading()
                        closePopup(web)
                    } else if (router.route(context, value)) {
                        web.stopLoading()
                        closePopup(web)
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    scheduleGoogleClose(view, url)
                }

                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val value = request?.url?.toString() ?: return false
                    if (router.isGoogleUrl(value)) {
                        googleSeen = true
                        return false
                    }
                    val routed = router.route(context, value)
                    if (routed) {
                        lastExternal = value
                        closePopup(view)
                    }
                    return routed
                }

                @Deprecated("Deprecated in Java")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                    val value = url ?: return false
                    if (router.isGoogleUrl(value)) {
                        googleSeen = true
                        return false
                    }
                    val routed = router.route(context, value)
                    if (routed) closePopup(view)
                    return routed
                }
            }
            popup.webChromeClient = chromeClient()
            showPopup(popup)
            transport.webView = popup
            message.sendToTarget()
        }
    }

    val mainClient = remember(context) {
        object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                router.route(context, request.url.toString())

            @Deprecated("Deprecated in Java")
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean =
                url?.let { router.route(context, it) } ?: false

            override fun onReceivedHttpError(
                view: WebView,
                request: WebResourceRequest,
                response: WebResourceResponse
            ) {
                viewModel.onHttpError(response.statusCode, request.isForMainFrame, ::fallbackOnce)
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError
            ) {
                viewModel.onTransportError(error.errorCode, request.isForMainFrame, ::fallbackOnce)
            }

            override fun onPageFinished(view: WebView, url: String?) {
                val current = url ?: return
                if (current == Vx.blank || current != view.url || !viewModel.onTopFinished(current)) return
                view.postVisualStateCallback(
                    SystemClock.uptimeMillis(),
                    object : WebView.VisualStateCallback() {
                        override fun onComplete(requestId: Long) {
                            viewModel.onVisual(current) {
                                if (!pageReady) {
                                    pageReady = true
                                    viewModel.login()
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(
                                            context, Manifest.permission.POST_NOTIFICATIONS
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                        }
                    }
                )
            }
        }
    }

    BackHandler(enabled = true) {
        popups.lastOrNull()?.let {
            if (it.canGoBack()) it.goBack() else closePopup(it)
            return@BackHandler
        }
        if (mainWeb.canGoBack()) mainWeb.goBack()
    }

    DisposableEffect(target, lifecycleOwner) {
        attachDeck()
        configureWebView(mainWeb)
        mainWeb.webChromeClient = chromeClient()
        mainWeb.webViewClient = mainClient
        mainWeb.stopLoading()
        mainWeb.loadUrl(target)
        resumeTop()

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    runCatching { CookieManager.getInstance().flush() }
                    (listOf(mainWeb) + popups).forEach { it.onPause(); it.pauseTimers() }
                }
                Lifecycle.Event.ON_START -> {
                    resumeTop()
                    (listOf(mainWeb) + popups).forEach {
                        runCatching { it.evaluateJavascript(Vx.wakeScript, null) }
                        runCatching { it.requestFocus() }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { CookieManager.getInstance().flush() }
            fileCallback?.onReceiveValue(null)
            pendingPermission?.deny()
            popups.toList().asReversed().forEach(::closePopup)
            (mainWeb.parent as? ViewGroup)?.removeView(mainWeb)
            mainWeb.stopLoading()
            mainWeb.destroy()
        }
    }

    Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize().safeDrawingPadding()
                .graphicsLayer(alpha = if (pageReady) 1f else 0f),
            factory = { attachDeck(); root },
            update = { attachDeck() }
        )
        AnimatedVisibility(visible = !pageReady, enter = fadeIn(), exit = fadeOut()) {
            EntryContent()
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun configureWebView(web: WebView) {
    CookieManager.getInstance().apply {
        setAcceptCookie(true)
        setAcceptThirdPartyCookies(web, true)
    }
    web.apply {
        requestFocus(View.FOCUS_DOWN)
        isFocusable = true
        isFocusableInTouchMode = true
        overScrollMode = View.OVER_SCROLL_NEVER
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
        setLayerType(View.LAYER_TYPE_HARDWARE, null)
        setInitialScale(0)
        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            setSupportMultipleWindows(true)
            javaScriptCanOpenWindowsAutomatically = true
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            useWideViewPort = true
            loadWithOverviewMode = true
            cacheMode = WebSettings.LOAD_DEFAULT
            userAgentString = WebSettings.getDefaultUserAgent(context).replace(Vx.uaWv, "")
            builtInZoomControls = true
            displayZoomControls = false
            loadsImagesAutomatically = true
            blockNetworkImage = false
            blockNetworkLoads = false
            offscreenPreRaster = false
            setNeedInitialFocus(true)
            setSupportZoom(true)
        }
    }
}

private fun buildChooserIntent(context: Context): Pair<Intent, Uri?> {
    val content = Intent(Intent.ACTION_GET_CONTENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = "*/*"
        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
    }
    val output = runCatching {
        val dir = File(context.cacheDir, "uploads").apply { mkdirs() }
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            File(dir, "capture.jpg")
        )
    }.getOrNull()
    val camera = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
        if (output != null) putExtra(MediaStore.EXTRA_OUTPUT, output)
    }
    val chooser = Intent(Intent.ACTION_CHOOSER).apply {
        putExtra(Intent.EXTRA_INTENT, content)
        if (output != null) putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(camera))
    }
    return chooser to output
}

private fun String.isHttpUrl(): Boolean = runCatching {
    val scheme = Uri.parse(this).scheme.orEmpty()
    scheme.equals(Vx.http, true) || scheme.equals(Vx.https, true)
}.getOrDefault(false)

private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
