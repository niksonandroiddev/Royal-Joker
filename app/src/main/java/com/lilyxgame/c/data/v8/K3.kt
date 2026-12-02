package com.lilyxgame.c.data.v8

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

class K3(context: Context) {
    private val manager = context.applicationContext
        .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    suspend fun d(): Boolean = runCatching {
        val active = manager.activeNetwork ?: return false
        manager.getNetworkCapabilities(active)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }.getOrDefault(false)
}
