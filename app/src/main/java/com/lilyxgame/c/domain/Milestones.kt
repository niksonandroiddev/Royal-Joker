package com.lilyxgame.c.domain

import com.lilyxgame.c.game.level.Chapters

/** Long-term milestones shown beside the daily challenges. */
enum class MilestoneId(
    val title: String,
    val description: String,
    val target: Int
) {
    STARS_30("Star Gazer", "Earn 30 stars across the vault.", 30),
    STARS_70("Constellation", "Earn 70 stars across the vault.", 70),
    CHESTS_10("Chest Cracker", "Open 10 royal chests.", 10),
    TILES_100("Demolitionist", "Destroy 100 cracked tiles.", 100),
    CHAPTER_1("Foyer Cleared", "Complete every level of The Velvet Foyer.", Chapters.LEVELS_PER_CHAPTER),
    CHAPTER_2("Mirrors Cleared", "Complete every level of the Hall of Mirrors.", Chapters.LEVELS_PER_CHAPTER),
    CHAPTER_3("Stair Cleared", "Complete every level of The Gilded Stair.", Chapters.LEVELS_PER_CHAPTER),
    CHAPTER_4("Vault Cleared", "Complete every level of Joker's Inner Vault.", Chapters.LEVELS_PER_CHAPTER),
    RANK_5("Confidant", "Reach the rank of Crown Confidant.", 5),
    MASTER_FAMILY("Family Jeweler", "Master any jewel family (Virtuoso III).", 1),
    SHOWTIME_10("Impresario", "Trigger Joker Showtime 10 times.", 10),
    STREAK_5("Hot Hand", "Reach a 5-victory win streak.", 5);

    val reward: RewardBundle
        get() = when (this) {
            STARS_30 -> RewardBundle(xp = 150, boosters = mapOf(BoosterType.GOLDEN_KEY to 1))
            STARS_70 -> RewardBundle(xp = 300, boosters = mapOf(BoosterType.COLOR_FAN to 2))
            CHESTS_10 -> RewardBundle(xp = 150, boosters = mapOf(BoosterType.ROYAL_HAMMER to 2))
            CHAPTER_1 -> RewardBundle(xp = 200, boosters = mapOf(BoosterType.EXTRA_MOVES to 1))
            CHAPTER_2 -> RewardBundle(xp = 250, boosters = mapOf(BoosterType.GOLDEN_KEY to 2))
            CHAPTER_3 -> RewardBundle(xp = 300, boosters = mapOf(BoosterType.COLOR_FAN to 2))
            CHAPTER_4 -> RewardBundle(xp = 500, collectionPoints = 200)
            TILES_100 -> RewardBundle(xp = 200, boosters = mapOf(BoosterType.SHUFFLE_CARDS to 2))
            RANK_5 -> RewardBundle(xp = 200, collectionPoints = 50)
            MASTER_FAMILY -> RewardBundle(xp = 250, boosters = mapOf(BoosterType.COLOR_FAN to 1))
            SHOWTIME_10 -> RewardBundle(xp = 250, boosters = mapOf(BoosterType.ROYAL_HAMMER to 2))
            STREAK_5 -> RewardBundle(xp = 200, boosters = mapOf(BoosterType.EXTRA_MOVES to 2))
        }
}

object Milestones {

    fun progressFor(
        id: MilestoneId,
        stats: LifetimeStats,
        totalStars: Int,
        completedInChapter: (Int) -> Int,
        xp: Int,
        masteredFamilies: Int
    ): Int = when (id) {
        MilestoneId.STARS_30, MilestoneId.STARS_70 -> totalStars
        MilestoneId.CHESTS_10 -> stats.chestsDelivered
        MilestoneId.TILES_100 -> stats.tilesBroken
        MilestoneId.CHAPTER_1 -> completedInChapter(0)
        MilestoneId.CHAPTER_2 -> completedInChapter(1)
        MilestoneId.CHAPTER_3 -> completedInChapter(2)
        MilestoneId.CHAPTER_4 -> completedInChapter(3)
        MilestoneId.RANK_5 -> MasqueradeRanks.rankFor(xp).index
        MilestoneId.MASTER_FAMILY -> masteredFamilies
        MilestoneId.SHOWTIME_10 -> stats.showtimes
        MilestoneId.STREAK_5 -> stats.bestWinStreak
    }.coerceAtMost(id.target)
}

/** Star-count chests claimable on the vault map. */
object StarChests {
    data class StarChest(val starsRequired: Int, val reward: RewardBundle)

    val all = listOf(
        StarChest(15, RewardBundle(xp = 100, boosters = mapOf(BoosterType.GOLDEN_KEY to 1))),
        StarChest(35, RewardBundle(xp = 150, boosters = mapOf(BoosterType.ROYAL_HAMMER to 2))),
        StarChest(60, RewardBundle(xp = 200, boosters = mapOf(BoosterType.COLOR_FAN to 2))),
        StarChest(
            90,
            RewardBundle(xp = 300, boosters = mapOf(BoosterType.EXTRA_MOVES to 2), collectionPoints = 50)
        ),
        StarChest(
            110,
            RewardBundle(
                xp = 500,
                boosters = mapOf(BoosterType.GOLDEN_KEY to 3, BoosterType.COLOR_FAN to 3),
                collectionPoints = 100
            )
        )
    )
}
