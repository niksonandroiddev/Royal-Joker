package com.lilyxgame.c.domain

import java.util.TimeZone

/**
 * Local-calendar day counter without java.time (minSdk 24, no desugaring).
 * Daily challenges and gifts reset at local midnight.
 */
open class GameClock {
    open fun nowMillis(): Long = System.currentTimeMillis()

    fun todayEpochDay(): Long {
        val now = nowMillis()
        val offset = TimeZone.getDefault().getOffset(now)
        return (now + offset) / MILLIS_PER_DAY
    }

    companion object {
        const val MILLIS_PER_DAY = 86_400_000L
    }
}
