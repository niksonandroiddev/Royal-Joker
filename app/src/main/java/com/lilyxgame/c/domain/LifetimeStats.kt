package com.lilyxgame.c.domain

import com.lilyxgame.c.game.engine.MoveEvents
import com.lilyxgame.c.game.model.SpecialType

/**
 * Cumulative lifetime statistics. Feeds the Records screen, achievements
 * and long-term milestones.
 */
data class LifetimeStats(
    val gamesPlayed: Int = 0,
    val victories: Int = 0,
    val perfectLevels: Int = 0,
    val totalJewels: Int = 0,
    val longestChain: Int = 0,
    val highestLevelScore: Int = 0,
    val bestSingleMoveScore: Int = 0,
    val locksOpened: Int = 0,
    val chainsBroken: Int = 0,
    val tilesBroken: Int = 0,
    val envelopesOpened: Int = 0,
    val chestsDelivered: Int = 0,
    val bombsCreated: Int = 0,
    val crownsCreated: Int = 0,
    val wildsCreated: Int = 0,
    val prismsCreated: Int = 0,
    val specialCombos: Int = 0,
    val cascadesTotal: Int = 0,
    val bestCascadeChain: Int = 0,
    val showtimes: Int = 0,
    val loopsClosed: Int = 0,
    val giftsClaimed: Int = 0,
    val dailyChallengesCompleted: Int = 0,
    val boostersUsed: Int = 0,
    val bestWinStreak: Int = 0
) {
    val specialsCreated: Int get() = bombsCreated + crownsCreated + wildsCreated + prismsCreated

    fun absorb(events: MoveEvents): LifetimeStats = copy(
        totalJewels = totalJewels + events.totalJewelsCleared,
        longestChain = maxOf(longestChain, events.chainLength),
        bestSingleMoveScore = maxOf(bestSingleMoveScore, events.scoreGained),
        locksOpened = locksOpened + events.locksOpened,
        chainsBroken = chainsBroken + events.chainsBroken,
        tilesBroken = tilesBroken + events.tilesBroken,
        envelopesOpened = envelopesOpened + events.envelopesOpened,
        chestsDelivered = chestsDelivered + events.chestsDelivered,
        bombsCreated = bombsCreated + (events.specialsCreated[SpecialType.CARD_BOMB] ?: 0),
        crownsCreated = crownsCreated + (events.specialsCreated[SpecialType.CROWN_CLEAR] ?: 0),
        wildsCreated = wildsCreated + (events.specialsCreated[SpecialType.JOKER_WILD] ?: 0),
        prismsCreated = prismsCreated + (events.specialsCreated[SpecialType.RAINBOW_PRISM] ?: 0),
        specialCombos = specialCombos + events.combosPerformed,
        cascadesTotal = cascadesTotal + events.cascades,
        bestCascadeChain = maxOf(bestCascadeChain, events.cascades),
        loopsClosed = loopsClosed + if (events.closedLoop) 1 else 0
    )
}
