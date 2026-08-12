package com.lilyxgame.c.domain

import com.lilyxgame.c.game.engine.MoveEvents

/** The player's Masquerade Rank ladder. XP thresholds are cumulative. */
object MasqueradeRanks {

    data class Rank(
        val index: Int,
        val title: String,
        val xpRequired: Int,
        val reward: RewardBundle
    )

    val all = listOf(
        Rank(0, "Masked Guest", 0, RewardBundle()),
        Rank(
            1, "Velvet Dancer", 300,
            RewardBundle(boosters = mapOf(BoosterType.GOLDEN_KEY to 1), frameId = "velvet")
        ),
        Rank(
            2, "Card Courtier", 800,
            RewardBundle(boosters = mapOf(BoosterType.ROYAL_HAMMER to 2))
        ),
        Rank(
            3, "Gilded Trickster", 1600,
            RewardBundle(boosters = mapOf(BoosterType.COLOR_FAN to 2), frameId = "gilded")
        ),
        Rank(
            4, "Vault Whisperer", 2800,
            RewardBundle(boosters = mapOf(BoosterType.EXTRA_MOVES to 2), collectionPoints = 50)
        ),
        Rank(
            5, "Crown Confidant", 4400,
            RewardBundle(
                boosters = mapOf(BoosterType.GOLDEN_KEY to 2, BoosterType.SHUFFLE_CARDS to 2),
                frameId = "crown"
            )
        ),
        Rank(
            6, "Prism Virtuoso", 6600,
            RewardBundle(boosters = mapOf(BoosterType.COLOR_FAN to 3), collectionPoints = 100)
        ),
        Rank(
            7, "Joker's Right Hand", 9500,
            RewardBundle(
                boosters = mapOf(BoosterType.ROYAL_HAMMER to 3, BoosterType.EXTRA_MOVES to 2),
                frameId = "joker"
            )
        ),
        Rank(
            8, "Masquerade Royalty", 13500,
            RewardBundle(
                boosters = mapOf(
                    BoosterType.GOLDEN_KEY to 3,
                    BoosterType.COLOR_FAN to 3,
                    BoosterType.SHUFFLE_CARDS to 3
                ),
                collectionPoints = 200
            )
        ),
        Rank(
            9, "Heist Legend", 19000,
            RewardBundle(
                boosters = mapOf(
                    BoosterType.GOLDEN_KEY to 5,
                    BoosterType.ROYAL_HAMMER to 5,
                    BoosterType.COLOR_FAN to 5,
                    BoosterType.EXTRA_MOVES to 5,
                    BoosterType.SHUFFLE_CARDS to 5
                ),
                frameId = "legend"
            )
        )
    )

    fun rankFor(xp: Int): Rank = all.last { xp >= it.xpRequired }

    fun nextRank(xp: Int): Rank? = all.firstOrNull { xp < it.xpRequired }

    /** 0..1 progress from the current rank toward the next. */
    fun progressToNext(xp: Int): Float {
        val current = rankFor(xp)
        val next = nextRank(xp) ?: return 1f
        val span = next.xpRequired - current.xpRequired
        return ((xp - current.xpRequired).toFloat() / span).coerceIn(0f, 1f)
    }

    /** Ranks crossed when XP moves from [before] to [after]. */
    fun ranksGained(before: Int, after: Int): List<Rank> =
        all.filter { it.xpRequired in (before + 1)..after }
}

/** All XP awards in one testable place. */
object XpRules {
    const val LEVEL_COMPLETE = 50
    const val PER_STAR = 25
    const val THREE_STAR_BONUS = 40
    const val FIRST_CLEAR_BONUS = 30
    const val LONG_CHAIN = 5       // chains of 8+
    const val SPECIAL_COMBO = 10
    const val SHOWTIME = 15
    const val CHEST = 15
    const val DAILY_CHALLENGE = 40

    fun forVictory(stars: Int, firstClear: Boolean, streakMultiplier: Float): Int {
        var xp = LEVEL_COMPLETE + stars * PER_STAR
        if (stars >= 3) xp += THREE_STAR_BONUS
        if (firstClear) xp += FIRST_CLEAR_BONUS
        return (xp * streakMultiplier).toInt()
    }

    fun forMoveEvents(events: MoveEvents): Int {
        var xp = 0
        if (events.chainLength >= 8) xp += LONG_CHAIN
        xp += events.combosPerformed * SPECIAL_COMBO
        xp += events.chestsDelivered * CHEST
        return xp
    }
}

/** Consecutive-victory streak: a temporary reward multiplier, never a punishment. */
object WinStreak {
    fun multiplier(streak: Int): Float = 1f + 0.1f * streak.coerceAtMost(5)

    fun label(streak: Int): String? = when {
        streak >= 5 -> "UNSTOPPABLE ×${"%.1f".format(multiplier(streak))}"
        streak >= 3 -> "ON FIRE ×${"%.1f".format(multiplier(streak))}"
        streak >= 2 -> "WIN STREAK ×${"%.1f".format(multiplier(streak))}"
        else -> null
    }
}
