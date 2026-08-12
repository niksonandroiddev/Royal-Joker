package com.lilyxgame.c

import com.lilyxgame.c.data.SaveCodec
import com.lilyxgame.c.data.SaveData
import com.lilyxgame.c.domain.AchievementId
import com.lilyxgame.c.domain.Achievements
import com.lilyxgame.c.domain.BoosterInventory
import com.lilyxgame.c.domain.BoosterType
import com.lilyxgame.c.domain.CollectionState
import com.lilyxgame.c.domain.DailyChallengeGenerator
import com.lilyxgame.c.domain.DailyGiftState
import com.lilyxgame.c.domain.JewelMastery
import com.lilyxgame.c.domain.LifetimeStats
import com.lilyxgame.c.domain.MasqueradeRanks
import com.lilyxgame.c.domain.MetaProgression
import com.lilyxgame.c.domain.ProgressState
import com.lilyxgame.c.domain.WinStreak
import com.lilyxgame.c.domain.XpRules
import com.lilyxgame.c.game.engine.MoveEvents
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.SpecialType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MetaSystemsTest {

    // ------------------------------------------------------------ XP & ranks

    @Test
    fun `xp for victory scales with stars, first clear and streak`() {
        val base = XpRules.forVictory(stars = 1, firstClear = false, streakMultiplier = 1f)
        val threeStar = XpRules.forVictory(stars = 3, firstClear = true, streakMultiplier = 1f)
        assertTrue(threeStar > base)
        val streaked = XpRules.forVictory(stars = 1, firstClear = false, streakMultiplier = 1.5f)
        assertEquals((base * 1.5f).toInt(), streaked)
    }

    @Test
    fun `rank ladder resolves and reports gains`() {
        assertEquals(0, MasqueradeRanks.rankFor(0).index)
        assertEquals(1, MasqueradeRanks.rankFor(300).index)
        assertEquals(9, MasqueradeRanks.rankFor(999999).index)
        val gained = MasqueradeRanks.ranksGained(250, 900)
        assertEquals(listOf(1, 2), gained.map { it.index })
        assertTrue(MasqueradeRanks.progressToNext(150) in 0.49f..0.51f)
    }

    @Test
    fun `win streak multiplier caps at five`() {
        assertEquals(1f, WinStreak.multiplier(0), 0.001f)
        assertEquals(1.5f, WinStreak.multiplier(5), 0.001f)
        assertEquals(1.5f, WinStreak.multiplier(50), 0.001f)
        assertNull(WinStreak.label(1))
        assertNotNull(WinStreak.label(3))
    }

    // ---------------------------------------------------------- achievements

    @Test
    fun `achievements unlock from stats`() {
        val stats = LifetimeStats(victories = 10, longestChain = 12, showtimes = 1)
        val unlocked = Achievements.newlyUnlocked(stats, alreadyUnlocked = emptySet())
        assertTrue(AchievementId.FIRST_HEIST in unlocked)
        assertTrue(AchievementId.TEN_VICTORIES in unlocked)
        assertTrue(AchievementId.CHAIN_MASTER in unlocked)
        assertTrue(AchievementId.SHOWTIME in unlocked)
        assertFalse(AchievementId.PRISM_ARCHITECT in unlocked)

        // Already unlocked achievements never fire twice.
        val again = Achievements.newlyUnlocked(stats, unlocked.toSet())
        assertTrue(again.isEmpty())
    }

    // ------------------------------------------------------------ collection

    @Test
    fun `collection records discovery, mastery and best chains`() {
        val state = CollectionState()
        val (afterFirst, crossedNone) = state.record(JewelColor.RUBY, 30, chainLength = 6)
        assertTrue(afterFirst[JewelColor.RUBY].discovered)
        assertEquals(6, afterFirst[JewelColor.RUBY].bestChain)
        assertTrue(crossedNone.isEmpty())

        val (afterMastery, crossed) = afterFirst.record(JewelColor.RUBY, 30, chainLength = 4)
        assertEquals(listOf(1), crossed) // crossed the 50 threshold
        assertEquals(60, afterMastery[JewelColor.RUBY].collected)
        assertEquals(6, afterMastery[JewelColor.RUBY].bestChain)
        assertEquals(1, afterMastery[JewelColor.RUBY].masteryLevel)
        assertTrue(JewelMastery.progressToNext(60) > 0f)
    }

    // ---------------------------------------------------------------- dailies

    @Test
    fun `daily challenges are deterministic per day and reset on a new day`() {
        val day100 = DailyChallengeGenerator.generate(100)
        val day100b = DailyChallengeGenerator.generate(100)
        assertEquals(day100.challenges, day100b.challenges)
        assertEquals(3, day100.challenges.size)

        val other = DailyChallengeGenerator.generate(101)
        assertNotEquals(day100.challenges, other.challenges)

        // Same day: progress preserved.
        val progressed = day100.copy(
            challenges = day100.challenges.map { it.advance(1) }
        )
        val refreshed = DailyChallengeGenerator.refreshed(progressed, 100)
        assertEquals(progressed, refreshed)

        // New day: regenerated.
        val nextDay = DailyChallengeGenerator.refreshed(progressed, 101)
        assertEquals(101, nextDay.epochDay)
        assertEquals(other.challenges, nextDay.challenges)
    }

    @Test
    fun `daily gift claims once per day and never punishes missed days`() {
        val fresh = DailyGiftState()
        assertTrue(fresh.canClaim(500))
        val (afterClaim, reward) = fresh.claim(500)!!
        assertFalse(reward.isEmpty)
        assertEquals(1, afterClaim.streakIndex)
        assertFalse(afterClaim.canClaim(500))
        assertNull(afterClaim.claim(500))

        // Miss three days: the track position is kept.
        assertTrue(afterClaim.canClaim(504))
        val (afterGap, _) = afterClaim.claim(504)!!
        assertEquals(2, afterGap.streakIndex)

        // The track wraps after seven claims.
        var state = DailyGiftState(streakIndex = 6)
        val (wrapped, _) = state.claim(600)!!
        assertEquals(0, wrapped.streakIndex)
    }

    // ------------------------------------------------------------ save codec

    @Test
    fun `save data round-trips through json`() {
        val original = SaveData(
            progress = ProgressState(mapOf(1 to com.lilyxgame.c.domain.LevelResult(3, 4500))),
            xp = 1234,
            grantedRanks = setOf(0, 1),
            boosters = BoosterInventory(mapOf(BoosterType.GOLDEN_KEY to 4)),
            collection = CollectionState(
                mapOf(JewelColor.RUBY to com.lilyxgame.c.domain.JewelStats(true, 321, 9)),
                bonusPoints = 55
            ),
            unlockedAchievements = setOf(AchievementId.FIRST_HEIST),
            stats = LifetimeStats(victories = 7, longestChain = 11, chestsDelivered = 3),
            dailyChallenges = DailyChallengeGenerator.generate(200),
            dailyGift = DailyGiftState(199, 3, 10),
            winStreak = 4,
            claimedMilestones = setOf(com.lilyxgame.c.domain.MilestoneId.STARS_30),
            claimedStarChests = setOf(15)
        )
        val decoded = SaveCodec.decode(SaveCodec.encode(original))
        assertEquals(original, decoded)
    }

    @Test
    fun `corrupted or missing save falls back to defaults`() {
        assertEquals(SaveData(), SaveCodec.decode(null))
        assertEquals(SaveData(), SaveCodec.decode(""))
        assertEquals(SaveData(), SaveCodec.decode("not json at all {{{"))

        // Partially corrupted: intact sections survive, broken ones default.
        val decoded = SaveCodec.decode("""{"xp": 700, "boosters": "garbage"}""")
        assertEquals(700, decoded.xp)
        assertEquals(SaveData().boosters, decoded.boosters)
        // Starter boosters are the safe default.
        assertTrue(decoded.boosters[BoosterType.ROYAL_HAMMER] > 0)
    }

    // ------------------------------------------------------- level end flow

    private fun eventsWith(block: MoveEvents.() -> Unit): MoveEvents = MoveEvents().apply(block)

    @Test
    fun `victory records stars, streak, xp and collection`() {
        val save = SaveData()
        val totals = eventsWith {
            addJewel(JewelColor.RUBY, 25)
            chainLength = 8
        }
        val outcome = MetaProgression.applyLevelEnd(
            save = save,
            levelId = 1,
            victory = true,
            stars = 3,
            score = 5000,
            totals = totals,
            bestChainByColor = mapOf(JewelColor.RUBY to 8),
            showtimes = 1,
            boostersUsed = 0,
            today = 300
        )
        assertEquals(3, outcome.save.progress.starsFor(1))
        assertEquals(5000, outcome.save.progress.bestScoreFor(1))
        assertEquals(1, outcome.winStreak)
        assertTrue(outcome.xpGained > 0)
        assertTrue(outcome.save.xp >= outcome.xpGained)
        assertEquals(25, outcome.save.collection[JewelColor.RUBY].collected)
        assertEquals(8, outcome.save.collection[JewelColor.RUBY].bestChain)
        assertTrue(AchievementId.FIRST_HEIST in outcome.save.unlockedAchievements)
        assertTrue(AchievementId.PERFECT_VAULT in outcome.save.unlockedAchievements)
        assertEquals(1, outcome.save.stats.showtimes)

        // Defeat afterwards: streak resets, stats keep counting, progress intact.
        val defeat = MetaProgression.applyLevelEnd(
            outcome.save, 2, victory = false, stars = 0, score = 100,
            totals = MoveEvents(), bestChainByColor = emptyMap(),
            showtimes = 0, boostersUsed = 1, today = 300
        )
        assertEquals(0, defeat.winStreak)
        assertEquals(3, defeat.save.progress.starsFor(1))
        assertEquals(2, defeat.save.stats.gamesPlayed)
        assertEquals(1, defeat.save.stats.boostersUsed)
    }

    @Test
    fun `level unlock chain follows completion and star gates`() {
        var progress = ProgressState()
        assertTrue(progress.isUnlocked(1))
        assertFalse(progress.isUnlocked(2))
        progress = progress.record(1, 2, 1000)
        assertTrue(progress.isUnlocked(2))
        assertFalse(progress.isUnlocked(12)) // chapter 2 star gate

        for (level in 1..11) progress = progress.record(level, 2, 1000)
        // 22 stars >= 12 needed for chapter 2.
        assertTrue(progress.isUnlocked(12))
    }

    @Test
    fun `claims are guarded against double collection`() {
        var save = SaveData(progress = ProgressState(
            (1..10).associateWith { com.lilyxgame.c.domain.LevelResult(3, 1000) }
        ))
        // 30 stars: star chest at 15 is claimable exactly once.
        val claim = MetaProgression.claimStarChest(save, 15)
        assertNotNull(claim)
        save = claim!!.first
        assertNull(MetaProgression.claimStarChest(save, 15))
        // Chest above the current stars is rejected.
        assertNull(MetaProgression.claimStarChest(save, 110))

        // Milestone: 30 stars milestone claimable once.
        val milestone = MetaProgression.claimMilestone(save, com.lilyxgame.c.domain.MilestoneId.STARS_30)
        assertNotNull(milestone)
        assertNull(MetaProgression.claimMilestone(milestone!!.first, com.lilyxgame.c.domain.MilestoneId.STARS_30))
    }

    @Test
    fun `boosters consume down to zero and never below`() {
        var save = SaveData(boosters = BoosterInventory(mapOf(BoosterType.COLOR_FAN to 1)))
        val used = MetaProgression.useBooster(save, BoosterType.COLOR_FAN)
        assertNotNull(used)
        assertEquals(0, used!!.boosters[BoosterType.COLOR_FAN])
        assertNull(MetaProgression.useBooster(used, BoosterType.COLOR_FAN))
    }

    @Test
    fun `granting a reward with xp can rank up and auto-grant rank rewards`() {
        val save = SaveData()
        val (after, ranks) = MetaProgression.grant(
            save,
            com.lilyxgame.c.domain.RewardBundle(xp = 900)
        )
        assertEquals(900, after.xp)
        assertEquals(listOf(1, 2), ranks.map { it.index })
        // Velvet Dancer's frame arrived automatically.
        assertTrue("velvet" in after.unlockedFrames)
        assertTrue(after.boosters[BoosterType.GOLDEN_KEY] > SaveData().boosters[BoosterType.GOLDEN_KEY])
    }
}
