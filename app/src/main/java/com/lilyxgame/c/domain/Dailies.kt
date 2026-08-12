package com.lilyxgame.c.domain

import com.lilyxgame.c.game.engine.MoveEvents
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.SpecialType
import kotlin.random.Random

/** What a daily challenge counts. */
enum class ChallengeKind {
    COLLECT_COLOR,      // param = JewelColor ordinal
    CREATE_SPECIALS,    // param = SpecialType ordinal, -1 = any
    WIN_LEVELS,
    LONG_CHAIN,         // target chains of length >= param
    ACTIVATE_SHOWTIME,
    BREAK_OBSTACLES,
    EARN_SCORE,
    FUSE_COMBOS
}

data class DailyChallenge(
    val kind: ChallengeKind,
    val param: Int,
    val target: Int,
    val progress: Int = 0,
    val claimed: Boolean = false
) {
    val done: Boolean get() = progress >= target
    val fraction: Float get() = (progress.toFloat() / target).coerceIn(0f, 1f)

    val description: String
        get() = when (kind) {
            ChallengeKind.COLLECT_COLOR ->
                "Collect $target ${JewelColor.entries[param].shortName} jewels"
            ChallengeKind.CREATE_SPECIALS ->
                if (param < 0) "Create $target special pieces"
                else "Create $target ${SpecialType.entries[param].displayName}s"
            ChallengeKind.WIN_LEVELS -> "Win $target heists"
            ChallengeKind.LONG_CHAIN -> "Make $target chains of $param+ jewels"
            ChallengeKind.ACTIVATE_SHOWTIME -> "Activate Joker Showtime $target times"
            ChallengeKind.BREAK_OBSTACLES -> "Destroy $target obstacles"
            ChallengeKind.EARN_SCORE -> "Earn $target points in total"
            ChallengeKind.FUSE_COMBOS -> "Fuse $target special combinations"
        }

    val reward: RewardBundle
        get() = when (kind) {
            ChallengeKind.ACTIVATE_SHOWTIME,
            ChallengeKind.FUSE_COMBOS ->
                RewardBundle(xp = XpRules.DAILY_CHALLENGE, boosters = mapOf(BoosterType.ROYAL_HAMMER to 1))
            ChallengeKind.WIN_LEVELS ->
                RewardBundle(xp = XpRules.DAILY_CHALLENGE, boosters = mapOf(BoosterType.EXTRA_MOVES to 1))
            ChallengeKind.LONG_CHAIN ->
                RewardBundle(xp = XpRules.DAILY_CHALLENGE, boosters = mapOf(BoosterType.SHUFFLE_CARDS to 1))
            else -> RewardBundle(xp = XpRules.DAILY_CHALLENGE, collectionPoints = 20)
        }

    fun absorb(events: MoveEvents): DailyChallenge {
        if (done) return this
        val gain = when (kind) {
            ChallengeKind.COLLECT_COLOR -> events.jewelsCleared[JewelColor.entries[param]] ?: 0
            ChallengeKind.CREATE_SPECIALS ->
                if (param < 0) events.totalSpecialsCreated
                else events.specialsCreated[SpecialType.entries[param]] ?: 0
            ChallengeKind.LONG_CHAIN -> if (events.chainLength >= param) 1 else 0
            ChallengeKind.BREAK_OBSTACLES -> events.obstaclesDestroyed
            ChallengeKind.EARN_SCORE -> events.scoreGained
            ChallengeKind.FUSE_COMBOS -> events.combosPerformed
            ChallengeKind.WIN_LEVELS, ChallengeKind.ACTIVATE_SHOWTIME -> 0
        }
        return advance(gain)
    }

    fun advance(by: Int): DailyChallenge =
        if (by <= 0 || done) this else copy(progress = (progress + by).coerceAtMost(target))
}

data class DailyChallengeState(
    val epochDay: Long = -1,
    val challenges: List<DailyChallenge> = emptyList()
) {
    val allDone: Boolean get() = challenges.isNotEmpty() && challenges.all { it.done }
}

object DailyChallengeGenerator {

    /** Three deterministic challenges for a given day. */
    fun generate(epochDay: Long): DailyChallengeState {
        val rng = Random(epochDay * 7919 + 42)
        val colors = listOf(
            JewelColor.RUBY, JewelColor.SAPPHIRE, JewelColor.TOPAZ,
            JewelColor.EMERALD, JewelColor.AMETHYST
        )
        val pool = mutableListOf(
            DailyChallenge(ChallengeKind.COLLECT_COLOR, colors.random(rng).ordinal, 80 + rng.nextInt(5) * 10),
            DailyChallenge(ChallengeKind.CREATE_SPECIALS, SpecialType.CARD_BOMB.ordinal, 3 + rng.nextInt(3)),
            DailyChallenge(ChallengeKind.CREATE_SPECIALS, -1, 5 + rng.nextInt(4)),
            DailyChallenge(ChallengeKind.WIN_LEVELS, 0, 2 + rng.nextInt(2)),
            DailyChallenge(ChallengeKind.LONG_CHAIN, 7 + rng.nextInt(3), 3),
            DailyChallenge(ChallengeKind.ACTIVATE_SHOWTIME, 0, 1 + rng.nextInt(2)),
            DailyChallenge(ChallengeKind.BREAK_OBSTACLES, 0, 15 + rng.nextInt(4) * 5),
            DailyChallenge(ChallengeKind.EARN_SCORE, 0, 8000 + rng.nextInt(5) * 1000),
            DailyChallenge(ChallengeKind.FUSE_COMBOS, 0, 2 + rng.nextInt(2))
        )
        pool.shuffle(rng)
        return DailyChallengeState(epochDay, pool.take(3))
    }

    /** Refresh when the calendar day changed; otherwise keep current progress. */
    fun refreshed(current: DailyChallengeState, today: Long): DailyChallengeState =
        if (current.epochDay == today && current.challenges.size == 3) current else generate(today)
}

// ---------------------------------------------------------------- daily gift

data class DailyGiftState(
    val lastClaimEpochDay: Long = -1,
    /** Position on the 7-day track, 0-based; advances on each claim, wraps after 7. */
    val streakIndex: Int = 0,
    val totalClaims: Int = 0
) {
    fun canClaim(today: Long): Boolean = today != lastClaimEpochDay

    /**
     * Claim today's gift. Missing days never resets the track position -
     * the player simply resumes where they left off.
     */
    fun claim(today: Long): Pair<DailyGiftState, RewardBundle>? {
        if (!canClaim(today)) return null
        val reward = DailyGifts.rewardFor(streakIndex)
        val next = copy(
            lastClaimEpochDay = today,
            streakIndex = (streakIndex + 1) % DailyGifts.TRACK_LENGTH,
            totalClaims = totalClaims + 1
        )
        return next to reward
    }
}

object DailyGifts {
    const val TRACK_LENGTH = 7

    /** Escalating 7-day track; day 7 is the grand gift. */
    fun rewardFor(index: Int): RewardBundle = when (index) {
        0 -> RewardBundle(xp = 40)
        1 -> RewardBundle(xp = 50, collectionPoints = 10)
        2 -> RewardBundle(boosters = mapOf(BoosterType.SHUFFLE_CARDS to 1), xp = 30)
        3 -> RewardBundle(boosters = mapOf(BoosterType.GOLDEN_KEY to 1), xp = 40)
        4 -> RewardBundle(boosters = mapOf(BoosterType.ROYAL_HAMMER to 1), xp = 50)
        5 -> RewardBundle(boosters = mapOf(BoosterType.COLOR_FAN to 1), xp = 60)
        else -> RewardBundle(
            xp = 120,
            boosters = mapOf(BoosterType.EXTRA_MOVES to 1, BoosterType.GOLDEN_KEY to 1),
            collectionPoints = 30
        )
    }
}
