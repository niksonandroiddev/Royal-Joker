package com.lilyxgame.c.game.engine

import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.PieceInstance
import com.lilyxgame.c.game.model.Position
import com.lilyxgame.c.game.model.SpecialType

/** Feedback tier of a clear step; the UI maps these to praise labels and shake. */
enum class ClearFlair { NORMAL, NICE, GREAT, BRILLIANT, AMAZING, SPECTACULAR }

/**
 * One visual beat of a move resolution. The engine emits an ordered list of steps;
 * the UI plays them back with animation, applying [boardAfter] as each beat lands.
 */
sealed class BoardStep {
    /** Board snapshot after this step has fully applied. */
    abstract val boardAfter: Board

    data class Clear(
        val positions: Set<Position>,
        /** Score awarded per position, for score popups. */
        val scoreAt: Map<Position, Int>,
        val flair: ClearFlair,
        val comboLabel: String?,
        val cascadeDepth: Int,
        /** Positions where a special detonated (epicenters for shockwaves). */
        val epicenters: Set<Position>,
        override val boardAfter: Board
    ) : BoardStep()

    data class SpecialSpawn(
        val position: Position,
        val type: SpecialType,
        override val boardAfter: Board
    ) : BoardStep()

    data class ObstacleHit(
        /** Damaged-but-alive obstacle positions (for wobble animation). */
        val damaged: Set<Position>,
        /** Fully broken obstacle positions. */
        val broken: Set<Position>,
        val brokenTiles: Set<Position>,
        override val boardAfter: Board
    ) : BoardStep()

    data class Gravity(
        /** Piece id -> (from, to) for every falling piece. */
        val moves: Map<Long, Pair<Position, Position>>,
        /** New pieces entering from above the top edge, keyed by landing position. */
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
