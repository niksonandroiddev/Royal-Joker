package com.lilyxgame.c.core.n2

internal object A1 {
    fun z(a: IntArray): String {
        val sb = StringBuilder(a.size)
        var i = 0
        while (i < a.size) {
            sb.append((a[i] xor (0x5B + (i and 0x1F))).toChar())
            i++
        }
        return sb.toString()
    }

    fun d(a: IntArray): String = z(a)
}
