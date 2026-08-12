package com.Knight.Gran.data.repo.seven

import com.Knight.Gran.utils.content.Content.pokie
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess

class SevenService(
    private val client: HttpClient,
) {
    suspend fun seven(
        string: String,
        map: Map<String, String>
    ): Boolean {
        val body = map.entries.joinToString(pokie(intArrayOf(38))) { (key, value) -> "$key=$value" }

        return client.post(string) {
            contentType(ContentType.Application.FormUrlEncoded)
            setBody(body)
        }.status.isSuccess()
    }
}
