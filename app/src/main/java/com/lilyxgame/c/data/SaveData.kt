package com.lilyxgame.c.data

import com.lilyxgame.c.domain.AchievementId
import com.lilyxgame.c.domain.BoosterInventory
import com.lilyxgame.c.domain.CollectionState
import com.lilyxgame.c.domain.DailyChallengeState
import com.lilyxgame.c.domain.DailyGiftState
import com.lilyxgame.c.domain.GameSettings
import com.lilyxgame.c.domain.LifetimeStats
import com.lilyxgame.c.domain.MilestoneId
import com.lilyxgame.c.domain.ProgressState

/** The whole persisted state of the game. Missing/corrupted data falls back to defaults. */
data class SaveData(
    val progress: ProgressState = ProgressState(),
    val xp: Int = 0,
    /** Rank indices whose rank-up rewards were already granted. */
    val grantedRanks: Set<Int> = setOf(0),
    val unlockedFrames: Set<String> = setOf("classic"),
    val selectedFrame: String = "classic",
    val boosters: BoosterInventory = BoosterInventory.STARTER,
    val collection: CollectionState = CollectionState(),
    val unlockedAchievements: Set<AchievementId> = emptySet(),
    val stats: LifetimeStats = LifetimeStats(),
    val dailyChallenges: DailyChallengeState = DailyChallengeState(),
    val dailyGift: DailyGiftState = DailyGiftState(),
    val winStreak: Int = 0,
    val claimedMilestones: Set<MilestoneId> = emptySet(),
    /** Claimed star chests, keyed by their star requirement. */
    val claimedStarChests: Set<Int> = emptySet(),
    val settings: GameSettings = GameSettings()
)
