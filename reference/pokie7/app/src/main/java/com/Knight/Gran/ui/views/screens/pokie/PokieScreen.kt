package com.Knight.Gran.ui.views.screens.pokie

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.WebView
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.Knight.Gran.ui.components.CustomPhotoChooser
import com.Knight.Gran.ui.views.screens.pokie.seven.SevenO.setupChromeClient
import com.Knight.Gran.ui.views.screens.pokie.seven.SevenO.setupViewClient
import com.Knight.Gran.ui.views.screens.pokie.seven.SevenT.setupViewSettings
import com.Knight.Gran.ui.views.screens.pokie.seven.SevenS.photoPath
import com.Knight.Gran.ui.views.screens.launch.StartScreenContent
import com.Knight.Gran.ui.views.screens.launch.rememberStartScreenText

@Composable
fun PokieScreen(
    param: String,
    onClose: () -> Unit,
    wi: () -> Unit,
    isIt: () -> Unit,
    save: (param: String) -> Unit
) {
    val context = LocalContext.current
    val activity = LocalActivity.current as ComponentActivity
    val loadingText = rememberStartScreenText()

    var showPhotoDialog by remember { mutableStateOf(false) }
    var isPageLoaded by remember { mutableStateOf(false) }
    var gate by remember { mutableStateOf<WebView?>(null) }

    val window = LocalActivity.current?.window
    val isOld = Build.VERSION.SDK_INT <= Build.VERSION_CODES.O_MR1
    if (window != null) {
        SideEffect {
            if (isOld) {
                WindowCompat.setDecorFitsSystemWindows(window, true)
            }
        }
    }

    val deck = remember {
        FrameLayout(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.WHITE)
        }
    }

    val veil = remember {
        FrameLayout(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isVisible = false
            setBackgroundColor(Color.WHITE)
        }
    }

    val view = remember {
        WebView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.WHITE)
        }
    }

    fun bind() {
        if (view.parent !== deck) {
            (view.parent as? ViewGroup)?.removeView(view)
            deck.addView(
                view,
                0,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
        }

        if (veil.parent !== deck) {
            (veil.parent as? ViewGroup)?.removeView(veil)
            deck.addView(
                veil,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
        }
    }

    fun rise(node: WebView) {
        gate?.takeIf { it !== node }?.let { old ->
            (old.parent as? ViewGroup)?.removeView(old)
            old.stopLoading()
            old.destroy()
        }
        gate = node
        (node.parent as? ViewGroup)?.removeView(node)
        veil.removeAllViews()
        veil.addView(
            node,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        veil.isVisible = true
    }

    fun fall(node: WebView? = gate) {
        val last = node ?: return
        if (last === gate) {
            gate = null
        }
        (last.parent as? ViewGroup)?.removeView(last)
        veil.removeAllViews()
        last.stopLoading()
        last.destroy()
        veil.isVisible = false
    }

    BackHandler(enabled = true) {
        gate?.let { top ->
            if (top.canGoBack()) {
                top.goBack()
            } else {
                fall(top)
            }
            return@BackHandler
        }

        if (view.canGoBack()) view.goBack()
    }

    val notificationsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) wi()
    }

    val fetchResultLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data
            if (uri != null) {
                photoPath?.onReceiveValue(arrayOf(uri))
            } else {
                photoPath?.onReceiveValue(null)
            }
        } else {
            photoPath?.onReceiveValue(null)
        }
        photoPath = null
    }

    var pendingPermissionRequest: PermissionRequest? by remember {
        mutableStateOf(null)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        pendingPermissionRequest?.let { pr ->
            if (granted) pr.grant(pr.resources) else pr.deny()
            pendingPermissionRequest = null
        }
    }

    DisposableEffect(activity.lifecycle, view) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    runCatching { CookieManager.getInstance().flush() }
                }

                else -> Unit
            }
        }
        activity.lifecycle.addObserver(observer)
        onDispose {
            activity.lifecycle.removeObserver(observer)
            fall()
            (view.parent as? ViewGroup)?.removeView(view)
            view.stopLoading()
            view.destroy()
        }
    }

    val chromeClient = remember(activity, context) {
        setupChromeClient(
            secContext = activity,
            fileChooserCallback = { fileChooserCallback ->
                photoPath?.onReceiveValue(null)
                photoPath = fileChooserCallback
                showPhotoDialog = true
            },
            permissionCallback = { pr ->
                if (ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    pr.grant(pr.resources)
                } else {
                    pendingPermissionRequest = pr
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            rise = ::rise,
            fall = ::fall
        )
    }

    val viewClient = remember(activity, context) {
        setupViewClient(
            secContext = activity,
            navigateToFirstScreen = {
                isIt()
                onClose()
            },
            navigateToSecondScreen = {
                isPageLoaded = true
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else wi()
                } else wi()
            },
            saveInfo = { newParam ->
                save(newParam)
            }
        )
    }

    LaunchedEffect(param) {
        isPageLoaded = false
        try {
            if (param.isNotBlank()) {
                bind()
                setupViewSettings(view)
                view.webChromeClient = chromeClient
                view.webViewClient = viewClient
                view.loadUrl(param)
            }
        } catch (e: Exception) {
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Black)
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .graphicsLayer(alpha = if (isPageLoaded) 1f else 0f),
            factory = {
                bind()
                deck
            },
            update = {
                bind()
            }
        )

        AnimatedVisibility(
            visible = !isPageLoaded,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            StartScreenContent(text = loadingText)
        }
    }

    CustomPhotoChooser(
        fetchResultLauncher = fetchResultLauncher,
        onDismiss = { showPhotoDialog = false },
        isVisible = showPhotoDialog
    )
}
