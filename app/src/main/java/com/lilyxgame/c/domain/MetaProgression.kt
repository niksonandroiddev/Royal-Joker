package com.lilyxgame.c.domain

import com.lilyxgame.c.data.SaveData
import com.lilyxgame.c.game.engine.MoveEvents
import com.lilyxgame.c.game.model.JewelColor

/**
 * Pure state transitions over [SaveData] for everything meta: XP, rank-ups,
 * rewards, victory/defeat bookkeeping, collections, achievements and dailies.
 */
object MetaProgression {

    // ------------------------------------------------------------- rewards

    /** Apply the non-XP parts of a reward. */
    private fun SaveData.applyNonXp(reward: RewardBundle): SaveData {
        var next = this
        if (reward.boosters.isNotEmpty()) {
            next = next.copy(
                boosters = reward.boosters.entries.fold(next.boosters) { inv, (type, count) ->
                    inv.add(type, count)
                }
            )
        }
        if (reward.collectionPoints > 0) {
            next = next.copy(
                collection = next.collection.copy(
                    bonusPoints = next.collection.bonusPoints + reward.collectionPoints
                )
            )
        }
        if (reward.frameId != null) {
            next = next.copy(unlockedFrames = next.unlockedFrames + reward.frameId)
        }
        return next
    }

    /** Add XP, auto-granting any crossed rank rewards. Rank rewards carry no XP. */
    fun addXp(save: SaveData, amount: Int): Pair<SaveData, List<MasqueradeRanks.Rank>> {
        if (amount <= 0) return save to emptyList()
        val after = save.xp + amount
        val gained = MasqueradeRanks.ranksGained(save.xp, after)
            .filter { it.index !in save.grantedRanks }
        var next = save.copy(xp = after, grantedRanks = save.grantedRanks + gained.map { it.index })
        for (rank in gained) next = next.applyNonXp(rank.reward)
        return next to gained
    }

    /** Grant a full reward bundle (gift, chest, achievement, milestone...). */
    fun grant(save: SaveData, reward: RewardBundle): Pair<SaveData, List<MasqueradeRanks.Rank>> {
        val (next, ranks) = addXp(save.applyNonXp(reward), reward.xp)
        return next to ranks
    }

    // ----------------------------------------------------------- level end

    data class LevelOutcome(
        val save: SaveData,
        val xpGained: Int,
        val ranksGained: List<MasqueradeRanks.Rank>,
        val newAchievements: List<AchievementId>,
        /** Mastery milestones crossed: color to new mastery level. */
        val masteryUps: List<Pair<JewelColor, Int>>,
        val completedChallenges: List<DailyChallenge>,
        val winStreak: Int
    )

    /**
     * All bookkeeping for a finished level.
     *
     * @param totals   merged MoveEvents of every move in the level
     * @param bestChainByColor longest chain per chain-color achieved this level
     * @param showtimes number of Showtime activations this level
     */
    fun applyLevelEnd(
        save: SaveData,
        levelId: Int,
        victory: Boolean,
        stars: Int,
        score: Int,
        totals: MoveEvents,
        bestChainByColor: Map<JewelColor, Int>,
        showtimes: Int,
        boostersUsed: Int,
        today: Long
    ): LevelOutcome {
        var next = save

        // 1. Collection + mastery milestones.
        val masteryUps = mutableListOf<Pair<JewelColor, Int>>()
        var collection = next.collection
        var masteryRewards = RewardBundle()
        for ((color, count) in totals.jewelsCleared) {
            val (updated, crossed) = collection.record(color, count, bestChainByColor[color] ?: 0)
            collection = updated
            for (level in crossed) {
                masteryUps += color to level
                masteryRewards += JewelMastery.rewardFor(level)
            }
        }
        next = next.copy(collection = collection)

        // 2. Progress, streak and stats.
        val firstClear = victory && !next.progress.isCompleted(levelId)
        if (victory) next = next.copy(progress = next.progress.record(levelId, stars, score))
        val streak = if (victory) next.winStreak + 1 else 0
        next = next.copy(winStreak = streak)

        var stats = next.stats.absorb(totals).copy(
            gamesPlayed = next.stats.gamesPlayed + 1,
            victories = next.stats.victories + if (victory) 1 else 0,
            perfectLevels = next.progress.perfectLevels,
            highestLevelScore = maxOf(next.stats.highestLevelScore, score),
            showtimes = next.stats.showtimes + showtimes,
            boostersUsed = next.stats.boostersUsed + boostersUsed,
            bestWinStreak = maxOf(next.stats.bestWinStreak, streak)
        )

        // 3. Daily challenges (refresh for today, then absorb this level).
        val dailyBefore = DailyChallengeGenerator.refreshed(next.dailyChallenges, today)
        val daily = dailyBefore.copy(
            challenges = dailyBefore.challenges.map { challenge ->
                var c = challenge.absorb(totals)
                if (victory && c.kind == ChallengeKind.WIN_LEVELS) c = c.advance(1)
                if (showtimes > 0 && c.kind == ChallengeKind.ACTIVATE_SHOWTIME) c = c.advance(showtimes)
                c
            }
        )
        val completedChallenges = daily.challenges.filterIndexed { i, c ->
            c.done && !dailyBefore.challenges[i].done
        }
        stats = stats.copy(
            dailyChallengesCompleted = stats.dailyChallengesCompleted + completedChallenges.size
        )
        next = next.copy(stats = stats, dailyChallenges = daily)

        // 4. XP: victory pay + play bonuses + mastery rewards.
        var xpGained = 0
        if (victory) {
            xpGained += XpRules.forVictory(stars, firstClear, WinStreak.multiplier(save.winStreak))
        }
        xpGained += XpRules.forMoveEvents(totals)
        xpGained += showtimes * XpRules.SHOWTIME
        xpGained += masteryRewards.xp

        val (afterMastery, _) = grant(next, masteryRewards.copy(xp = 0))
        next = afterMastery
        val (afterXp, ranksGained) = addXp(next, xpGained)
        next = afterXp

        // 5. Achievements unlocked by the new stats (auto-grant their rewards).
        val newAchievements = Achievements.newlyUnlocked(next.stats, next.unlockedAchievements)
        if (newAchievements.isNotEmpty()) {
            next = next.copy(unlockedAchievements = next.unlockedAchievements + newAchievements)
            var extraRanks = emptyList<MasqueradeRanks.Rank>()
            for (achievement in newAchievements) {
                val (granted, ranks) = grant(next, achievement.reward)
                next = granted
                extraRanks = extraRanks + ranks
            }
            return LevelOutcome(
                next, xpGained, ranksGained + extraRanks, newAchievements,
                masteryUps, completedChallenges, streak
            )
        }

        return LevelOutcome(next, xpGained, ranksGained, newAchievements, masteryUps, completedChallenges, streak)
    }

    // -------------------------------------------------------------- claims

    /** Claim a completed, unclaimed daily challenge by index. */
    fun claimChallenge(save: SaveData, index: Int, today: Long): Pair<SaveData, RewardBundle>? {
        val daily = DailyChallengeGenerator.refreshed(save.dailyChallenges, today)
        val challenge = daily.challenges.getOrNull(index) ?: return null
        if (!challenge.done || challenge.claimed) return null
        val updated = daily.copy(
            challenges = daily.challenges.mapIndexed { i, c ->
                if (i == index) c.copy(claimed = true) else c
            }
        )
        val (next, _) = grant(save.copy(dailyChallenges = updated), challenge.reward)
        return next to challenge.reward
    }

    /** Claim today's gift; also counts toward the Daily Devotee achievement. */
    fun claimDailyGift(save: SaveData, today: Long): Pair<SaveData, RewardBundle>? {
        val (giftState, reward) = save.dailyGift.claim(today) ?: return null
        var next = save.copy(
            dailyGift = giftState,
            stats = save.stats.copy(giftsClaimed = save.stats.giftsClaimed + 1)
        )
        val (granted, _) = grant(next, reward)
        next = granted
        val newAchievements = Achievements.newlyUnlocked(next.stats, next.unlockedAchievements)
        if (newAchievements.isNotEmpty()) {
            next = next.copy(unlockedAchievements = next.unlockedAchievements + newAchievements)
            for (achievement in newAchievements) next = grant(next, achievement.reward).first
        }
        return next to reward
    }

    fun claimStarChest(save: SaveData, starsRequired: Int): Pair<SaveData, RewardBundle>? {
        val chest = StarChests.all.firstOrNull { it.starsRequired == starsRequired } ?: return null
        if (starsRequired in save.claimedStarChests) return null
        if (save.progress.totalStars < starsRequired) return null
        val (next, _) = grant(save.copy(claimedStarChests = save.claimedStarChests + starsRequired), chest.reward)
        return next to chest.reward
    }

    fun claimMilestone(save: SaveData, id: MilestoneId): Pair<SaveData, RewardBundle>? {
        if (id in save.claimedMilestones) return null
        val progress = Milestones.progressFor(
            id, save.stats, save.progress.totalStars,
            { save.progress.completedInChapter(it) }, save.xp, save.collection.masteredFamilies
        )
        if (progress < id.target) return null
        val (next, _) = grant(save.copy(claimedMilestones = save.claimedMilestones + id), id.reward)
        return next to id.reward
    }

    /** Consume one booster; null when none left. */
    fun useBooster(save: SaveData, type: BoosterType): SaveData? {
        val inventory = save.boosters.consume(type) ?: return null
        return save.copy(
            boosters = inventory,
            stats = save.stats.copy(boostersUsed = save.stats.boostersUsed + 1)
        )
    }
}
