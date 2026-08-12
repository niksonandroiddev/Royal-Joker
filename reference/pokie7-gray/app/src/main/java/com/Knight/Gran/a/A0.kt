package com.Knight.Gran.a

import android.app.Application
import com.Knight.Gran.data.repo.seven.Seven.sevenModule
import com.Knight.Gran.di.dataModule
import com.Knight.Gran.di.domainModule
import com.Knight.Gran.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class A0 : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@A0)
            modules(
                listOf(
                    dataModule, viewModelModule, domainModule, sevenModule
                )
            )
        }
    }
}
