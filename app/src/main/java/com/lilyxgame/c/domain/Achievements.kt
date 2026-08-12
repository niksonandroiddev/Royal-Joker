package com.lilyxgame.c.domain

/**
 * Local achievements. Progress derives from [LifetimeStats], so only the
 * unlocked set needs persisting (for one-time celebrations).
 */
enum class AchievementId(
    val title: String,
    val description: String,
    val target: Int
) {
    FIRST_HEIST("First Heist", "Complete your first vault level.", 1),
    CHAIN_MASTER("Chain Master", "Connect a chain of 10 jewels.", 10),
    PERFECT_VAULT("Perfect Vault", "Earn three stars on any level.", 1),
    SHOWTIME("Showtime!", "Fill the meter and trigger Joker Showtime.", 1),
    VAULT_BREAKER("Vault Breaker", "Open 10 padlocks.", 10),
    CROWN_COLLECTOR("Crown Collector", "Create 15 Royal Crowns.", 15),
    PRISM_ARCHITECT("Prism Architect", "Forge 10 Rainbow Prisms from closed loops.", 10),
    TEN_VICTORIES("Ten Victories", "Win 10 heists.", 10),
    FIVE_PERFECT("Five Perfect Levels", "Earn three stars on 5 different levels.", 5),
    CASCADE_LEGEND("Cascade Legend", "Set off 15 cascades.", 15),
    COMBO_MAESTRO("Combo Maestro", "Fuse special pieces 10 times.", 10),
    TREASURE_HUNTER("Treasure Hunter", "Deliver 10 royal chests.", 10),
    ENVELOPE_SLEUTH("Envelope Sleuth", "Unseal 15 card envelopes.", 15),
    DAILY_DEVOTEE("Daily Devotee", "Claim 7 daily gifts.", 7),
    JEWEL_HOARDER("Jewel Hoarder", "Collect 5,000 jewels in total.", 5000);

    val reward: RewardBundle
        get() = when (this) {
            FIRST_HEIST -> RewardBundle(xp = 50)
            CHAIN_MASTER -> RewardBundle(xp = 80, boosters = mapOf(BoosterType.SHUFFLE_CARDS to 1))
            PERFECT_VAULT -> RewardBundle(xp = 80)
            SHOWTIME -> RewardBundle(xp = 100, boosters = mapOf(BoosterType.ROYAL_HAMMER to 1))
            VAULT_BREAKER -> RewardBundle(xp = 120, boosters = mapOf(BoosterType.GOLDEN_KEY to 2))
            CROWN_COLLECTOR -> RewardBundle(xp = 150, boosters = mapOf(BoosterType.COLOR_FAN to 1))
            PRISM_ARCHITECT -> RewardBundle(xp = 200, boosters = mapOf(BoosterType.COLOR_FAN to 2))
            TEN_VICTORIES -> RewardBundle(xp = 150, boosters = mapOf(BoosterType.EXTRA_MOVES to 1))
            FIVE_PERFECT -> RewardBundle(xp = 200, boosters = mapOf(BoosterType.GOLDEN_KEY to 1))
            CASCADE_LEGEND -> RewardBundle(xp = 180, boosters = mapOf(BoosterType.SHUFFLE_CARDS to 2))
            COMBO_MAESTRO -> RewardBundle(xp = 180, boosters = mapOf(BoosterType.ROYAL_HAMMER to 2))
            TREASURE_HUNTER -> RewardBundle(xp = 160, boosters = mapOf(BoosterType.EXTRA_MOVES to 2))
            ENVELOPE_SLEUTH -> RewardBundle(xp = 140, boosters = mapOf(BoosterType.GOLDEN_KEY to 1))
            DAILY_DEVOTEE -> RewardBundle(xp = 120, collectionPoints = 50)
            JEWEL_HOARDER -> RewardBundle(xp = 250, collectionPoints = 100)
        }
}

object Achievements {

    fun progressFor(id: AchievementId, stats: LifetimeStats): Int = when (id) {
        AchievementId.FIRST_HEIST -> stats.victories.coerceAtMost(1)
        AchievementId.CHAIN_MASTER -> stats.longestChain
        AchievementId.PERFECT_VAULT -> stats.perfectLevels.coerceAtMost(1)
        AchievementId.SHOWTIME -> stats.showtimes.coerceAtMost(1)
        AchievementId.VAULT_BREAKER -> stats.locksOpened
        AchievementId.CROWN_COLLECTOR -> stats.crownsCreated
        AchievementId.PRISM_ARCHITECT -> stats.prismsCreated
        AchievementId.TEN_VICTORIES -> stats.victories
        AchievementId.FIVE_PERFECT -> stats.perfectLevels
        AchievementId.CASCADE_LEGEND -> stats.cascadesTotal
        AchievementId.COMBO_MAESTRO -> stats.specialCombos
        AchievementId.TREASURE_HUNTER -> stats.chestsDelivered
        AchievementId.ENVELOPE_SLEUTH -> stats.envelopesOpened
        AchievementId.DAILY_DEVOTEE -> stats.giftsClaimed
        AchievementId.JEWEL_HOARDER -> stats.totalJewels
    }.coerceAtMost(id.target)

    /** Achievements newly earned given updated stats. */
    fun newlyUnlocked(stats: LifetimeStats, alreadyUnlocked: Set<AchievementId>): List<AchievementId> =
        AchievementId.entries.filter { it !in alreadyUnlocked && progressFor(it, stats) >= it.target }
}
