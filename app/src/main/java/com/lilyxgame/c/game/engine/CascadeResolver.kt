package com.lilyxgame.c.game.engine

import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.Cell
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.Piece
import com.lilyxgame.c.game.model.PieceInstance
import com.lilyxgame.c.game.model.Position
import kotlin.random.Random


class IdGen(start: Long = 1L) {
    private var next = start
    fun next(): Long = next++
}


class JewelGenerator(private val palette: List<JewelColor>, private val rng: Random) {
    private val totalWeight = palette.sumOf { it.spawnWeight }

    fun nextColor(): JewelColor {
        var roll = rng.nextInt(totalWeight)
        for (color in palette) {
            roll -= color.spawnWeight
            if (roll < 0) return color
        }
        return palette.last()
    }


    fun nextColorAvoiding(avoid: Set<JewelColor>): JewelColor {
        if (avoid.size >= palette.size) return nextColor()
        repeat(12) {
            val c = nextColor()
            if (c !in avoid) return c
        }
        return nextColor()
    }
}

object CascadeResolver {


    const val CASCADE_CLUSTER = 6

    data class GravityResult(
        val board: Board,

        val moves: Map<Long, Pair<Position, Position>>,

        val spawns: Map<Position, PieceInstance>
    ) {
        val any: Boolean get() = moves.isNotEmpty() || spawns.isNotEmpty()
    }





    fun applyGravity(
        board: Board,
        generator: JewelGenerator,
        idGen: IdGen,
        refill: Boolean = true
    ): GravityResult {
        val changes = mutableMapOf<Position, Cell>()
        val moves = mutableMapOf<Long, Pair<Position, Position>>()
        val spawns = mutableMapOf<Position, PieceInstance>()

        for (col in 0 until board.cols) {
            val freeRows = (0 until board.rows)
                .map { Position(col, it) }
                .filter { !board[it].isLocked }
            val fallingPieces = freeRows.mapNotNull { pos -> board[pos].piece?.let { pos to it } }


            val targetRows = freeRows.takeLast(fallingPieces.size)
            fallingPieces.forEachIndexed { i, (from, piece) ->
                val to = targetRows[i]
                if (from != to) {
                    moves[piece.id] = from to to
                }
                if (from != to) {
                    changes[to] = (changes[to] ?: board[to]).copy(piece = piece)
                    if (changes[from]?.piece?.id == piece.id || board[from].piece?.id == piece.id) {
                        val cleared = (changes[from] ?: board[from])
                        if (cleared.piece?.id == piece.id) changes[from] = cleared.copy(piece = null)
                    }
                }
            }

            if (refill) {
                val emptyTop = freeRows.take(freeRows.size - fallingPieces.size)
                for (pos in emptyTop) {
                    val jewel = PieceInstance(idGen.next(), Piece.Jewel(generator.nextColor()))
                    spawns[pos] = jewel
                    changes[pos] = (changes[pos] ?: board[pos]).copy(piece = jewel)
                }
            }
        }

        return GravityResult(board.withAll(changes), moves, spawns)
    }


    fun chestsAtBottom(board: Board): Set<Position> = buildSet {
        val row = board.rows - 1
        for (col in 0 until board.cols) {
            val pos = Position(col, row)
            if (board[pos].piece?.piece is Piece.Chest && !board[pos].isLocked) add(pos)
        }
    }





    fun findCascadeClusters(board: Board): List<Set<Position>> {
        val visited = mutableSetOf<Position>()
        val clusters = mutableListOf<Set<Position>>()
        board.forEach { pos, cell ->
            if (pos in visited || cell.isLocked) return@forEach
            val color = (cell.piece?.piece as? Piece.Jewel)?.color ?: return@forEach
            val cluster = mutableSetOf<Position>()
            val stack = ArrayDeque<Position>()
            stack += pos
            while (stack.isNotEmpty()) {
                val p = stack.removeLast()
                if (p in visited) continue
                val c = board[p]
                if (c.isLocked || (c.piece?.piece as? Piece.Jewel)?.color != color) continue
                visited += p
                cluster += p
                for (n in board.neighbors4(p)) if (n !in visited) stack += n
            }
            if (cluster.size >= CASCADE_CLUSTER) clusters += cluster
        }
        return clusters
    }
}
