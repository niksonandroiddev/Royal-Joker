package com.lilyxgame.c.core.n2

internal object H4 {
    fun q(values: IntArray, seed: Int, salt: Int): CharArray {
        var state = seed
        val output = CharArray(values.size)
        var index = 0
        while (index < values.size) {
            state = state * 1103515245 + 12345
            val mask = ((state ushr 19) xor (salt + index * 29)) and 0xFF
            val shifted = (values[index] - ((index * 17 + salt) and 0xFF)) and 0xFF
            output[index] = (shifted xor mask).toChar()
            index++
        }
        return output
    }
}
