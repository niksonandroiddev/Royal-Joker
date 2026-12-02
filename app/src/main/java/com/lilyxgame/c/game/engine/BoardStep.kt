package com.lilyxgame.c.game.engine

import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.PieceInstance
import com.lilyxgame.c.game.model.Position
import com.lilyxgame.c.game.model.SpecialType


enum class ClearFlair { NORMAL, NICE, GREAT, BRILLIANT, AMAZING, SPECTACULAR }





sealed class BoardStep {

    abstract val boardAfter: Board

    data class Clear(
        val positions: Set<Position>,

        val scoreAt: Map<Position, Int>,
        val flair: ClearFlair,
        val comboLabel: String?,
        val cascadeDepth: Int,

        val epicenters: Set<Position>,
        override val boardAfter: Board
    ) : BoardStep()

    data class SpecialSpawn(
        val position: Position,
        val type: SpecialType,
        override val boardAfter: Board
    ) : BoardStep()

    data class ObstacleHit(

        val damaged: Set<Position>,

        val broken: Set<Position>,
        val brokenTiles: Set<Position>,
        override val boardAfter: Board
    ) : BoardStep()

    data class Gravity(

        val moves: Map<Long, Pair<Position, Position>>,

        val spawns: Map<Position, PieceInstance>,
        override val boardAfter: Board
    ) : BoardStep()

    data class ChestDelivered(
        val positions: Set<Position>,
        override val boardAfter: Board
    ) : BoardStep()

    data class EnvelopeOpened(
        val positions: Set<Position>,
        override val boardAfter: Board
    ) : BoardStep()

    data class Shuffle(
        val reason: ShuffleReason,
        override val boardAfter: Board
    ) : BoardStep()

    enum class ShuffleReason { NO_MOVES, BOOSTER, SHOWTIME }
}
