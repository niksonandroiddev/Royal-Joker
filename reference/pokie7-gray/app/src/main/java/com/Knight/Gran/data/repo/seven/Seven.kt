package com.Knight.Gran.data.repo.seven

import android.webkit.WebSettings
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

object Seven {
    val sevenModule = module {
        single {
            HttpClient(OkHttp) {
                expectSuccess = false

                defaultRequest {
                    header(HttpHeaders.UserAgent, WebSettings.getDefaultUserAgent(androidContext()))
                }
            }
        }

        single { SevenService(client = get()) }
    }
}