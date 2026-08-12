package com.lilyxgame.c.game.engine

import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.Position
import com.lilyxgame.c.game.model.SpecialType

/** Result of trying to extend the current selection to a new cell. */
enum class LinkResult {
    /** The cell joins the chain. */
    EXTEND,

    /** The cell is the previous chain member: player is backtracking. */
    BACKTRACK,

    /** The cell closes a loop back onto an earlier chain member. */
    CLOSE_LOOP,

    /** The cell cannot join the chain. */
    REJECT
}

object ChainValidator {
    const val MIN_CHAIN = 3

    /** Minimum number of distinct jewels forming the ring when a loop is closed. */
    const val MIN_LOOP_RING = 6

    fun startChain(board: Board, pos: Position): Boolean =
        board.contains(pos) && board.isSelectable(pos)

    /**
     * Decide what happens when the drag moves over [next] while [path] is selected.
     * A chain may contain wild jokers anywhere; its color is the color of its
     * non-wild jewels (all non-wild members must share one color).
     */
    fun evaluate(board: Board, path: List<Position>, next: Position): LinkResult {
        if (path.isEmpty()) {
            return if (startChain(board, next)) LinkResult.EXTEND else LinkResult.REJECT
        }
        val last = path.last()
        if (next == last) return LinkResult.REJECT
        if (!board.contains(next) || !last.isAdjacent(next)) return LinkResult.REJECT
        if (path.size >= 2 && next == path[path.size - 2]) return LinkResult.BACKTRACK

        if (next in path) {
            // Only a genuine ring counts: back onto an earlier member with enough
            // distinct jewels in between.
            val ringSize = path.size - path.indexOf(next)
            return if (ringSize >= MIN_LOOP_RING) LinkResult.CLOSE_LOOP else LinkResult.REJECT
        }

        if (!board.isSelectable(next)) return LinkResult.REJECT
        val chainColor = chainColor(board, path)
        val nextColor = board.colorAt(next)
        return when {
            board.isWild(next) -> LinkResult.EXTEND
            chainColor == null -> LinkResult.EXTEND // chain is all wilds so far
            nextColor == chainColor -> LinkResult.EXTEND
            else -> LinkResult.REJECT
        }
    }

    /** The color of the chain's non-wild jewels, or null if every member is wild. */
    fun chainColor(board: Board, path: List<Position>): JewelColor? =
        path.firstNotNullOfOrNull { board.colorAt(it) }

    /** A releasable chain: at least [MIN_CHAIN] members including at least one colored jewel. */
    fun isValidChain(board: Board, path: List<Position>): Boolean =
        path.size >= MIN_CHAIN && chainColor(board, path) != null

    /**
     * The special piece earned by a released chain, or null.
     * Closed loops always forge a Rainbow Prism; otherwise length decides.
     */
    fun specialFor(chainLength: Int, closedLoop: Boolean): SpecialType? = when {
        closedLoop -> SpecialType.RAINBOW_PRISM
        chainLength >= 8 -> SpecialType.JOKER_WILD
        chainLength >= 6 -> SpecialType.CROWN_CLEAR
        chainLength >= 5 -> SpecialType.CARD_BOMB
        else -> null
    }
}
