package com.lilyxgame.c.game.engine

import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.Piece
import com.lilyxgame.c.game.model.Position
import com.lilyxgame.c.game.model.SpecialType

/**
 * Finds available player moves: a connectable 3-chain or a tappable special.
 * Used for deadlock detection, initial-board validation and hints.
 */
object MoveFinder {

    fun hasAnyMove(board: Board): Boolean = findChain(board) != null || findTappableSpecial(board) != null

    fun findTappableSpecial(board: Board): Position? {
        var found: Position? = null
        board.forEach { pos, cell ->
            if (found != null) return@forEach
            val special = cell.piece?.piece as? Piece.Special ?: return@forEach
            if (!cell.isLocked && special.type != SpecialType.JOKER_WILD) found = pos
        }
        return found
    }

    /**
     * A valid 3-chain: a middle jewel with two distinct compatible neighbors whose
     * non-wild members all share one color.
     */
    fun findChain(board: Board): List<Position>? {
        for (row in 0 until board.rows) for (col in 0 until board.cols) {
            val mid = Position(col, row)
            if (!board.isSelectable(mid)) continue
            val neighbors = board.neighbors8(mid).filter { board.isSelectable(it) }
            for (i in neighbors.indices) for (j in neighbors.indices) {
                if (i == j) continue
                val path = listOf(neighbors[i], mid, neighbors[j])
                if (ChainValidator.isValidChain(board, path) && sameColorChain(board, path)) {
                    return path
                }
            }
        }
        return null
    }

    private fun sameColorChain(board: Board, path: List<Position>): Boolean {
        val colors = path.mapNotNull { board.colorAt(it) }.distinct()
        return colors.size <= 1
    }
}
