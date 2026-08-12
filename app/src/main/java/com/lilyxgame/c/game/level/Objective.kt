package com.lilyxgame.c.game.level

import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.SpecialType

/**
 * Reusable level objective types. Progress is tracked by [com.lilyxgame.c.game.engine.ObjectiveEngine].
 */
sealed class Objective {
    abstract val target: Int

    data class CollectJewels(val color: JewelColor, override val target: Int) : Objective()
    data class ReachScore(override val target: Int) : Objective()
    data class ClearTiles(override val target: Int) : Objective()
    data class BreakChains(override val target: Int) : Objective()
    data class OpenLocks(override val target: Int) : Objective()
    data class OpenEnvelopes(override val target: Int) : Objective()
    data class DeliverChests(override val target: Int) : Objective()
    data class CreateSpecials(val type: SpecialType?, override val target: Int) : Objective()
    data class ActivateShowtime(override val target: Int) : Objective()

    val shortLabel: String
        get() = when (this) {
            is CollectJewels -> "Collect $target ${color.shortName}s"
            is ReachScore -> "Score $target"
            is ClearTiles -> "Break $target cracked tiles"
            is BreakChains -> "Cut $target chains"
            is OpenLocks -> "Open $target padlocks"
            is OpenEnvelopes -> "Unseal $target envelopes"
            is DeliverChests -> "Deliver $target chests"
            is CreateSpecials -> if (type == null) "Create $target specials" else "Create $target ${type.displayName}s"
            is ActivateShowtime -> "Trigger Showtime ×$target"
        }
}
