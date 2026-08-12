package com.Knight.Gran.data.repo.n

import com.Knight.Gran.utils.content.Content.pokie
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress

class NRepoImpl : NRepo {
    override suspend fun n(): Boolean {
        return runCatching {
            withContext(Dispatchers.IO) {
                InetAddress.getByName(pokie(intArrayOf(103, 111, 111, 103, 108, 101, 46, 99, 111, 109))).isReachable(5000)
            }
            true
        }.getOrElse { false }
    }
}
