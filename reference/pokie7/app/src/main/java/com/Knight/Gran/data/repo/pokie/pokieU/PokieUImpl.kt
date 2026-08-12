package com.Knight.Gran.data.repo.pokie.pokieU

import com.Knight.Gran.utils.content.Content.pokie
import java.util.Locale
import java.util.UUID

class PokieUImpl: PokieU {
    override fun get(): String {
       return String.format(Locale.ROOT, pokie(intArrayOf(37, 100)), UUID.randomUUID().mostSignificantBits and Long.MAX_VALUE)
    }
}