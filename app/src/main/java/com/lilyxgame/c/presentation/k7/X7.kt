package com.lilyxgame.c.presentation.k7

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Message
import android.provider.MediaStore
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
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
import com.lilyxgame.c.core.n2.P9
import com.lilyxgame.c.presentation.t6.V2
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import java.io.File
import java.util.Locale

private val Vx = P9

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun X7(
    target: String,
    onFallbackToGame: () -> Unit,
    router: N4 = koinInject(),
    viewModel: W2 = koinViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(context) {
        val activity = context.t1()
        val previous = activity?.requestedOrientation
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        onDispose {
            if (activity != null && previous != null) {
                activity.requestedOrientation = previous
            }
        }
    }
    val ownHost = remember(target) {
        runCatching {
            Uri.parse(target).host?.lowercase(Locale.US)?.removePrefix(Vx.www)
        }.getOrNull()
    }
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

    fun a1() {
        if (mainWeb.parent !== root) {
            (mainWeb.parent as? ViewGroup)?.removeView(mainWeb)
            root.addView(mainWeb, 0, FrameLayout.LayoutParams(MATCH, MATCH))
        }
        if (popupDeck.parent !== root) {
            (popupDeck.parent as? ViewGroup)?.removeView(popupDeck)
            root.addView(popupDeck, FrameLayout.LayoutParams(MATCH, MATCH))
        }
    }

    fun b1() {
        val top = popups.lastOrNull() ?: mainWeb
        (listOf(mainWeb) + popups).forEach { web ->
            val interactive = pageReady && web === top
            web.isEnabled = interactive
            web.isFocusable = interactive
            web.isFocusableInTouchMode = interactive
            web.importantForAccessibility = if (interactive) View.IMPORTANT_FOR_ACCESSIBILITY_YES
                else View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            if (!interactive) web.clearFocus()
            if (web === top) {
                web.onResume()
                web.resumeTimers()
            } else {
                web.onPause()
                web.pauseTimers()
            }
        }
    }

    fun c1(web: WebView) {
        popups.remove(web)
        (web.parent as? ViewGroup)?.removeView(web)
        popupDeck.addView(web, FrameLayout.LayoutParams(MATCH, MATCH))
        popups.add(web)
        popupDeck.isVisible = true
        b1()
    }

    fun d1(web: WebView? = popups.lastOrNull()) {
        val current = web ?: return
        val index = popups.indexOf(current)
        if (index < 0) return
        runCatching { CookieManager.getInstance().flush() }
        while (popups.size > index) {
            val top = popups.removeAt(popups.lastIndex)
            (top.parent as? ViewGroup)?.removeView(top)
            top.stopLoading()
            top.onPause()
            top.webChromeClient = null
            top.webViewClient = WebViewClient()
            top.removeAllViews()
            top.destroy()
        }
        popupDeck.isVisible = popups.isNotEmpty()
        b1()
        runCatching { mainWeb.evaluateJavascript(Vx.wakeScript, null) }
        runCatching { mainWeb.requestFocus() }
    }

    fun e1(web: WebView?) {
        d1(web)
    }

    fun f1() {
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
    fun g1(): WebChromeClient = object : WebChromeClient() {
        override fun onShowFileChooser(
            webView: WebView,
            filePathCallback: ValueCallback<Array<Uri>>,
            fileChooserParams: FileChooserParams
        ): Boolean {
            fileCallback?.onReceiveValue(null)
            fileCallback = filePathCallback
            val (intent, output) = r1(context)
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
            if (!pageReady) return false
            popupCreator(resultMsg)
            return true
        }

        override fun onCloseWindow(window: WebView?) {
            e1(window)
        }
    }

    popupCreator = { message ->
        val transport = message?.obj as? WebView.WebViewTransport
        if (transport != null) {
            val popup = WebView(context).apply {
                setBackgroundColor(Color.WHITE)
                q1(this)
            }
            var lastExternal: String? = null
            var googleSeen = false
            var callbackScheduled = false

            fun finishGoogle(web: WebView?, url: String?) {
                val current = web ?: return
                val value = url ?: return
                if (!googleSeen || callbackScheduled || router.b(value) || value != current.url) return
                if (!router.c(value)) return
                callbackScheduled = true
                current.postDelayed({ d1(current) }, GOOGLE_CALLBACK_MS)
            }

            popup.webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    val web = view ?: return
                    val value = url ?: return
                    if (router.b(value)) {
                        googleSeen = true
                    } else if (value == lastExternal) {
                        lastExternal = null
                        web.stopLoading()
                        d1(web)
                    } else if (router.a(context, value, ownHost)) {
                        web.stopLoading()
                        d1(web)
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    finishGoogle(view, url)
                }

                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val value = request?.url?.toString() ?: return false
                    if (router.b(value)) {
                        googleSeen = true
                        return false
                    }
                    val routed = router.a(context, value, ownHost)
                    if (routed) {
                        lastExternal = value
                        d1(view)
                    }
                    return routed
                }

                @Deprecated("Deprecated in Java")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                    val value = url ?: return false
                    if (router.b(value)) {
                        googleSeen = true
                        return false
                    }
                    val routed = router.a(context, value, ownHost)
                    if (routed) d1(view)
                    return routed
                }
            }
            popup.webChromeClient = g1()
            c1(popup)
            transport.webView = popup
            message.sendToTarget()
        }
    }

    val mainClient = remember(context) {
        object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                if (!pageReady || !request.isForMainFrame) false else router.a(context, request.url.toString(), ownHost)

            @Deprecated("Deprecated in Java")
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean =
                if (!pageReady) false else url?.let { router.a(context, it, ownHost) } ?: false

            override fun onReceivedHttpError(
                view: WebView,
                request: WebResourceRequest,
                response: WebResourceResponse
            ) {
                viewModel.b(response.statusCode, request.isForMainFrame, ::f1)
            }

            override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                viewModel.onMainStarted(url)
            }

            override fun onPageFinished(view: WebView, url: String?) {
                viewModel.onMainFinished(url, view.url) {
                    if (!pageReady) {
                        pageReady = true
                        b1()
                        viewModel.f()
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                context, Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            override fun onReceivedSslError(view: WebView, handler: android.webkit.SslErrorHandler, error: android.net.http.SslError) {
                handler.cancel()
            }
        }
    }

    BackHandler(enabled = true) {
        popups.lastOrNull()?.let {
            if (it.canGoBack()) it.goBack() else d1(it)
            return@BackHandler
        }
        if (pageReady && mainWeb.canGoBack()) mainWeb.goBack()
    }

    DisposableEffect(target, lifecycleOwner) {
        a1()
        q1(mainWeb)
        mainWeb.webChromeClient = g1()
        mainWeb.webViewClient = mainClient
        mainWeb.stopLoading()
        viewModel.beginLoad(target)
        mainWeb.loadUrl(target)
        b1()

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    runCatching { CookieManager.getInstance().flush() }
                    (listOf(mainWeb) + popups).forEach { it.onPause(); it.pauseTimers() }
                }
                Lifecycle.Event.ON_START -> {
                    b1()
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
            popups.toList().asReversed().forEach(::d1)
            (mainWeb.parent as? ViewGroup)?.removeView(mainWeb)
            mainWeb.stopLoading()
            mainWeb.destroy()
        }
    }

    Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize().safeDrawingPadding()
                .graphicsLayer(alpha = if (pageReady) 1f else 0f),
            factory = { a1(); root },
            update = { a1() }
        )
        AnimatedVisibility(visible = !pageReady, enter = fadeIn(), exit = fadeOut()) {
            V2()
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun q1(web: WebView) {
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        }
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
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.O_MR1) saveFormData = true
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.R) {
                allowFileAccessFromFileURLs = false
            }
        }
    }
}

private fun r1(context: Context): Pair<Intent, Uri?> {
    val content = Intent(Intent.ACTION_GET_CONTENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = Vx.anyFile
        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
    }
    val output = runCatching {
        val dir = File(context.cacheDir, Vx.uploadDir).apply { mkdirs() }
        FileProvider.getUriForFile(
            context,
            context.packageName + Vx.providerSuffix,
            File(dir, Vx.captureName)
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

private fun Context.t1(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}

private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
private const val GOOGLE_CALLBACK_MS = 2_000L
