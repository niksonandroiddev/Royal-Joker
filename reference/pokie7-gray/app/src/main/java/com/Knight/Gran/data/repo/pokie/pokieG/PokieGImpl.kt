package com.Knight.Gran.data.repo.pokie.pokieG
import android.annotation.SuppressLint
import android.content.Context
import com.Knight.Gran.data.repo.pokie.pokieG.po.Po.po
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PokieGImpl(private val context: Context) : PokieG {
    @SuppressLint("AdvertisingIdPolicy")
    override suspend fun get(): String {
        return withContext(Dispatchers.IO) {
            runCatching { po(context) }.getOrNull().toString()
        }
    }
}
