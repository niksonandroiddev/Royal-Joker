package com.lilyxgame.c.game.engine

import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.SpecialType

/**
 * Everything noteworthy that happened while resolving one player action.
 * Consumed by objectives, scoring HUD, the Showtime meter, achievements,
 * daily challenges, collection and records.
 */
data class MoveEvents(
    val jewelsCleared: MutableMap<JewelColor, Int> = mutableMapOf(),
    var chainLength: Int = 0,
    var closedLoop: Boolean = false,
    val specialsCreated: MutableMap<SpecialType, Int> = mutableMapOf(),
    val specialsActivated: MutableMap<SpecialType, Int> = mutableMapOf(),
    var combosPerformed: Int = 0,
    var comboNames: MutableList<String> = mutableListOf(),
    var tilesBroken: Int = 0,
    var chainsBroken: Int = 0,
    var locksOpened: Int = 0,
    var envelopesOpened: Int = 0,
    var chestsDelivered: Int = 0,
    var cascades: Int = 0,
    var scoreGained: Int = 0,
    var meterGained: Int = 0,
    var boardShuffled: Boolean = false
) {
    val totalJewelsCleared: Int get() = jewelsCleared.values.sum()
    val totalSpecialsCreated: Int get() = specialsCreated.values.sum()
    val obstaclesDestroyed: Int get() = tilesBroken + chainsBroken + locksOpened + envelopesOpened

    fun addJewel(color: JewelColor, count: Int = 1) {
        jewelsCleared[color] = (jewelsCleared[color] ?: 0) + count
    }

    fun addSpecialCreated(type: SpecialType) {
        specialsCreated[type] = (specialsCreated[type] ?: 0) + 1
    }

    fun addSpecialActivated(type: SpecialType) {
        specialsActivated[type] = (specialsActivated[type] ?: 0) + 1
    }

    /** Accumulate [other] into this (used for whole-level totals). */
    fun merge(other: MoveEvents) {
        for ((color, count) in other.jewelsCleared) addJewel(color, count)
        chainLength = maxOf(chainLength, other.chainLength)
        closedLoop = closedLoop || other.closedLoop
        for ((type, count) in other.specialsCreated) {
            specialsCreated[type] = (specialsCreated[type] ?: 0) + count
        }
        for ((type, count) in other.specialsActivated) {
            specialsActivated[type] = (specialsActivated[type] ?: 0) + count
        }
        combosPerformed += other.combosPerformed
        comboNames.addAll(other.comboNames)
        tilesBroken += other.tilesBroken
        chainsBroken += other.chainsBroken
        locksOpened += other.locksOpened
        envelopesOpened += other.envelopesOpened
        chestsDelivered += other.chestsDelivered
        cascades += other.cascades
        scoreGained += other.scoreGained
        meterGained += other.meterGained
        boardShuffled = boardShuffled || other.boardShuffled
    }
}
