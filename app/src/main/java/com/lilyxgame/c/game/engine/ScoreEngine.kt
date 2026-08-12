package com.lilyxgame.c.game.engine

import com.lilyxgame.c.game.model.SpecialType

/**
 * All score tuning in one place. Pure functions so balance is testable.
 */
object ScoreEngine {
    const val BASE_JEWEL = 10

    /** Score for a released chain of [length] jewels. Longer chains pay per-jewel bonuses. */
    fun chainScore(length: Int): Int {
        var total = 0
        for (i in 0 until length) {
            // 10, 10, 10, 15, 20, 25 ... each jewel past the third is worth more.
            total += BASE_JEWEL + (i - 2).coerceAtLeast(0) * 5
        }
        return total
    }

    /** Per-jewel score inside a special blast. */
    const val BLAST_JEWEL = 15

    /** Flat bonus for detonating a special piece. */
    fun specialBonus(type: SpecialType): Int = when (type) {
        SpecialType.CARD_BOMB -> 100
        SpecialType.CROWN_CLEAR -> 150
        SpecialType.JOKER_WILD -> 120
        SpecialType.RAINBOW_PRISM -> 250
    }

    /** Flat bonus for creating a special piece from a chain. */
    fun creationBonus(type: SpecialType): Int = when (type) {
        SpecialType.CARD_BOMB -> 50
        SpecialType.CROWN_CLEAR -> 80
        SpecialType.JOKER_WILD -> 120
        SpecialType.RAINBOW_PRISM -> 150
    }

    const val COMBO_BONUS = 300

    /** Multiplier applied to clears at a given cascade depth (0 = the player's own clear). */
    fun cascadeMultiplier(depth: Int): Double = 1.0 + 0.5 * depth.coerceAtMost(6)

    const val OBSTACLE_SCORE = 40
    const val CHEST_SCORE = 500
    const val ENVELOPE_SCORE = 200

    /** End-of-level bonus for each unused move. */
    const val UNUSED_MOVE_BONUS = 120

    /** Showtime meter capacity. */
    const val METER_MAX = 100

    fun meterForChain(length: Int): Int = if (length <= 3) 2 else (length - 2) * 2
    const val METER_SPECIAL_CREATED = 8
    const val METER_SPECIAL_ACTIVATED = 6
    const val METER_COMBO = 14
    const val METER_OBSTACLE = 4
    const val METER_CASCADE = 8

    fun starsFor(score: Int, thresholds: Triple<Int, Int, Int>, objectivesComplete: Boolean): Int {
        if (!objectivesComplete) return 0
        return when {
            score >= thresholds.third -> 3
            score >= thresholds.second -> 2
            else -> 1
        }
    }

    fun flairFor(chainLength: Int, cascadeDepth: Int, combo: Boolean): ClearFlair = when {
        combo -> ClearFlair.SPECTACULAR
        cascadeDepth >= 2 -> ClearFlair.AMAZING
        chainLength >= 10 -> ClearFlair.SPECTACULAR
        chainLength >= 8 -> ClearFlair.AMAZING
        cascadeDepth == 1 -> ClearFlair.BRILLIANT
        chainLength >= 6 -> ClearFlair.GREAT
        chainLength >= 5 -> ClearFlair.NICE
        else -> ClearFlair.NORMAL
    }
}
