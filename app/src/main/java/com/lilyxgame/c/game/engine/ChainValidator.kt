package com.lilyxgame.c.game.engine

import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.Position
import com.lilyxgame.c.game.model.SpecialType


enum class LinkResult {

    EXTEND,


    BACKTRACK,


    CLOSE_LOOP,


    REJECT
}

object ChainValidator {
    const val MIN_CHAIN = 3


    const val MIN_LOOP_RING = 6

    fun startChain(board: Board, pos: Position): Boolean =
        board.contains(pos) && board.isSelectable(pos)






    fun evaluate(board: Board, path: List<Position>, next: Position): LinkResult {
        if (path.isEmpty()) {
            return if (startChain(board, next)) LinkResult.EXTEND else LinkResult.REJECT
        }
        val last = path.last()
        if (next == last) return LinkResult.REJECT
        if (!board.contains(next) || !last.isAdjacent(next)) return LinkResult.REJECT
        if (path.size >= 2 && next == path[path.size - 2]) return LinkResult.BACKTRACK

        if (next in path) {


            val ringSize = path.size - path.indexOf(next)
            return if (ringSize >= MIN_LOOP_RING) LinkResult.CLOSE_LOOP else LinkResult.REJECT
        }

        if (!board.isSelectable(next)) return LinkResult.REJECT
        val chainColor = chainColor(board, path)
        val nextColor = board.colorAt(next)
        return when {
            board.isWild(next) -> LinkResult.EXTEND
            chainColor == null -> LinkResult.EXTEND
            nextColor == chainColor -> LinkResult.EXTEND
            else -> LinkResult.REJECT
        }
    }


    fun chainColor(board: Board, path: List<Position>): JewelColor? =
        path.firstNotNullOfOrNull { board.colorAt(it) }


    fun isValidChain(board: Board, path: List<Position>): Boolean =
        path.size >= MIN_CHAIN && chainColor(board, path) != null





    fun specialFor(chainLength: Int, closedLoop: Boolean): SpecialType? = when {
        closedLoop -> SpecialType.RAINBOW_PRISM
        chainLength >= 8 -> SpecialType.JOKER_WILD
        chainLength >= 6 -> SpecialType.CROWN_CLEAR
        chainLength >= 5 -> SpecialType.CARD_BOMB
        else -> null
    }
}
