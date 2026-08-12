package com.Knight.Gran.ui.views.screens.pokie.seven

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import com.Knight.Gran.utils.content.Content.pokie

object SevenT {

    private fun defaultAgent(context: Context): String {
        return WebSettings.getDefaultUserAgent(context)
            .replace(pokie(intArrayOf(59, 32, 119, 118)), "")
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun setupViewSettings(webView: WebView) {
        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, true)
        }

        webView.apply {
            requestFocus(View.FOCUS_DOWN)
            isFocusable = true
            isFocusableInTouchMode = true

            overScrollMode = View.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
            }

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true

                allowFileAccess = true
                allowContentAccess = true

                builtInZoomControls = true
                displayZoomControls = false
                useWideViewPort = true
                loadWithOverviewMode = true
                cacheMode = WebSettings.LOAD_DEFAULT
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                loadsImagesAutomatically = true
                blockNetworkImage = false
                blockNetworkLoads = false

                userAgentString = defaultAgent(context)

                javaScriptCanOpenWindowsAutomatically = true
                mediaPlaybackRequiresUserGesture = false
                offscreenPreRaster = false

                setSupportMultipleWindows(true)
                setNeedInitialFocus(true)
                setSupportZoom(true)
            }

            setInitialScale(0)
            setLayerType(View.LAYER_TYPE_HARDWARE, null)

            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.O_MR1) {
                settings.saveFormData = true
            }

            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.R) {
                settings.allowFileAccessFromFileURLs = false
            }
        }
    }
}