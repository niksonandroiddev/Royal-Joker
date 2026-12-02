package com.lilyxgame.c.domain

import com.lilyxgame.c.game.model.JewelColor


data class JewelStats(
    val discovered: Boolean = false,
    val collected: Int = 0,
    val bestChain: Int = 0
) {
    val masteryLevel: Int get() = JewelMastery.levelFor(collected)
}

object JewelMastery {

    val thresholds = listOf(50, 250, 1000, 5000)

    const val MAX_LEVEL = 4

    fun levelFor(collected: Int): Int = thresholds.count { collected >= it }

    fun nextThreshold(collected: Int): Int? = thresholds.firstOrNull { collected < it }

    fun progressToNext(collected: Int): Float {
        val next = nextThreshold(collected) ?: return 1f
        val prev = thresholds.lastOrNull { it <= collected } ?: 0
        return ((collected - prev).toFloat() / (next - prev)).coerceIn(0f, 1f)
    }

    fun titleFor(level: Int): String = when (level) {
        0 -> "Unmastered"
        1 -> "Apprentice I"
        2 -> "Connoisseur II"
        3 -> "Virtuoso III"
        else -> "Grandmaster IV"
    }


    fun rewardFor(level: Int): RewardBundle = when (level) {
        1 -> RewardBundle(xp = 40)
        2 -> RewardBundle(xp = 80, boosters = mapOf(BoosterType.SHUFFLE_CARDS to 1))
        3 -> RewardBundle(xp = 150, boosters = mapOf(BoosterType.COLOR_FAN to 1))
        else -> RewardBundle(xp = 300, boosters = mapOf(BoosterType.GOLDEN_KEY to 2))
    }
}

data class CollectionState(
    val stats: Map<JewelColor, JewelStats> = emptyMap(),

    val bonusPoints: Int = 0
) {
    operator fun get(color: JewelColor): JewelStats = stats[color] ?: JewelStats()

    val discoveredCount: Int get() = JewelColor.entries.count { this[it].discovered }
    val totalCollected: Int get() = stats.values.sumOf { it.collected } + bonusPoints


    fun record(color: JewelColor, count: Int, chainLength: Int): Pair<CollectionState, List<Int>> {
        val before = this[color]
        val after = JewelStats(
            discovered = true,
            collected = before.collected + count,
            bestChain = maxOf(before.bestChain, chainLength)
        )
        val crossed = (before.masteryLevel + 1..after.masteryLevel).toList()
        return copy(stats = stats + (color to after)) to crossed
    }


    val masteredFamilies: Int get() = stats.values.count { it.masteryLevel >= 3 }
}
