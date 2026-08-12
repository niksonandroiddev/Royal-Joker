package com.lilyxgame.c.domain

/** The five earnable boosters. No purchases exist; these come from play. */
enum class BoosterType(val displayName: String, val description: String) {
    GOLDEN_KEY(
        "Golden Key",
        "Opens one padlock or golden chain instantly. Costs no move."
    ),
    ROYAL_HAMMER(
        "Royal Hammer",
        "Smashes one chosen cell: jewel, lock and cracked tile all at once. Costs no move."
    ),
    COLOR_FAN(
        "Color Fan",
        "Sweeps every free jewel of one chosen color off the board. Costs no move."
    ),
    EXTRA_MOVES(
        "Extra Moves",
        "Grants 5 additional moves when the vault clock runs low."
    ),
    SHUFFLE_CARDS(
        "Shuffle Cards",
        "Reshuffles all free jewels without spending a move."
    )
}

data class BoosterInventory(val counts: Map<BoosterType, Int> = emptyMap()) {
    operator fun get(type: BoosterType): Int = counts[type] ?: 0

    fun add(type: BoosterType, amount: Int): BoosterInventory =
        copy(counts = counts + (type to (this[type] + amount).coerceAtLeast(0)))

    fun consume(type: BoosterType): BoosterInventory? =
        if (this[type] <= 0) null else add(type, -1)

    companion object {
        /** A new thief's starter kit. */
        val STARTER = BoosterInventory(
            mapOf(
                BoosterType.GOLDEN_KEY to 1,
                BoosterType.ROYAL_HAMMER to 2,
                BoosterType.SHUFFLE_CARDS to 1
            )
        )
    }
}

/** A bundle of fictional rewards granted by gifts, ranks, milestones and chests. */
data class RewardBundle(
    val xp: Int = 0,
    val boosters: Map<BoosterType, Int> = emptyMap(),
    /** Cosmetic collection points feeding jewel mastery. */
    val collectionPoints: Int = 0,
    /** Cosmetic profile frame unlocked, if any. */
    val frameId: String? = null
) {
    val isEmpty: Boolean
        get() = xp == 0 && boosters.isEmpty() && collectionPoints == 0 && frameId == null

    operator fun plus(other: RewardBundle): RewardBundle = RewardBundle(
        xp = xp + other.xp,
        boosters = (boosters.keys + other.boosters.keys).associateWith {
            (boosters[it] ?: 0) + (other.boosters[it] ?: 0)
        },
        collectionPoints = collectionPoints + other.collectionPoints,
        frameId = other.frameId ?: frameId
    )

    fun describe(): List<String> = buildList {
        if (xp > 0) add("+$xp XP")
        for ((type, count) in boosters) if (count > 0) add("$count× ${type.displayName}")
        if (collectionPoints > 0) add("+$collectionPoints Collection Points")
        if (frameId != null) add("New profile frame")
    }
}
