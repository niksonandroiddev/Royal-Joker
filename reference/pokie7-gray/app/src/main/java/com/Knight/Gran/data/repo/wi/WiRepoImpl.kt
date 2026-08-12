package com.Knight.Gran.data.repo.wi

import android.content.Context
import com.onesignal.OneSignal
import com.onesignal.OneSignal.Debug
import com.onesignal.OneSignal.login
import com.onesignal.debug.LogLevel
import com.Knight.Gran.data.repo.datastore.DataStoreRepo
import com.Knight.Gran.utils.content.Content.pokie

class WiRepoImpl(private val context: Context, private val dataStoreRepo: DataStoreRepo) :
    WiRepo {
    override fun wi() {
        OneSignal.initWithContext(context, pokie(intArrayOf(49, 50, 55, 48, 49, 99, 52, 51, 45, 99, 99, 98, 48, 45, 52, 51, 49, 48, 45, 57, 53, 100, 100, 45, 97, 48, 54, 54, 55, 53, 52, 98, 101, 102, 50, 48)))
        login(dataStoreRepo.getOne())
        Debug.logLevel = LogLevel.NONE
    }
}