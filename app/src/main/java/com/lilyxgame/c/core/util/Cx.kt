package com.lilyxgame.c.core.util

/**
 * Tiny runtime decoder for app-specific literals. Values are stored as int arrays
 * and rebuilt at call time, so no plaintext endpoint hosts, keys, ids, store names,
 * or field names are committed in source. The mask rolls per index to avoid a
 * single trivially-recoverable constant.
 */
internal object Cx {
    fun d(a: IntArray): String {
        val sb = StringBuilder(a.size)
        var i = 0
        while (i < a.size) {
            sb.append((a[i] xor (0x5B + (i and 0x1F))).toChar())
            i++
        }
        return sb.toString()
    }
}
