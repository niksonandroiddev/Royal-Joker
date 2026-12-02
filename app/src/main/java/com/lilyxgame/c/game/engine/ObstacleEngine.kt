package com.lilyxgame.c.game.engine

import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.Cell
import com.lilyxgame.c.game.model.LockType
import com.lilyxgame.c.game.model.Piece
import com.lilyxgame.c.game.model.Position









object ObstacleEngine {

    data class Damage(
        val board: Board,

        val damagedLocks: Set<Position>,

        val brokenChains: Set<Position>,
        val brokenPadlocks: Set<Position>,

        val brokenTiles: Set<Position>,

        val damagedTiles: Set<Position>,

        val envelopesOpened: Set<Position>
    ) {
        val any: Boolean
            get() = damagedLocks.isNotEmpty() || brokenChains.isNotEmpty() ||
                brokenPadlocks.isNotEmpty() || brokenTiles.isNotEmpty() ||
                damagedTiles.isNotEmpty() || envelopesOpened.isNotEmpty()
    }





    fun applyDamage(board: Board, cleared: Set<Position>, blasted: Set<Position>): Damage {
        val changes = mutableMapOf<Position, Cell>()
        fun current(pos: Position): Cell = changes[pos] ?: board[pos]

        val damagedLocks = mutableSetOf<Position>()
        val brokenChains = mutableSetOf<Position>()
        val brokenPadlocks = mutableSetOf<Position>()
        val brokenTiles = mutableSetOf<Position>()
        val damagedTiles = mutableSetOf<Position>()
        val envelopesOpened = mutableSetOf<Position>()


        for (pos in cleared + blasted) {
            val cell = current(pos)
            if (cell.tileHp > 0) {
                val hit = if (pos in blasted) 2 else 1
                val hp = (cell.tileHp - hit).coerceAtLeast(0)
                changes[pos] = current(pos).copy(tileHp = hp)
                if (hp == 0) brokenTiles += pos else damagedTiles += pos
            }
        }



        val adjacencyHits = mutableMapOf<Position, Int>()
        for (pos in cleared) {
            for (n in board.neighbors4(pos)) {
                adjacencyHits[n] = (adjacencyHits[n] ?: 0) + 1
            }
        }

        for ((pos, hitCount) in adjacencyHits) {
            if (pos in cleared) continue
            val cell = current(pos)
            when {
                cell.isLocked -> {
                    val destroyedByBlast = pos in blasted
                    val hp = if (destroyedByBlast) 0 else (cell.lockHp - hitCount).coerceAtLeast(0)
                    if (hp == 0) {
                        if (cell.lock == LockType.CHAIN) brokenChains += pos else brokenPadlocks += pos
                        changes[pos] = cell.copy(lock = null, lockHp = 0)
                    } else {
                        damagedLocks += pos
                        changes[pos] = cell.copy(lockHp = hp)
                    }
                }

                cell.piece?.piece is Piece.Envelope -> {
                    envelopesOpened += pos
                    changes[pos] = cell.copy(piece = null)
                }
            }
        }


        for (pos in blasted) {
            if (pos in cleared) continue
            val cell = current(pos)
            if (cell.isLocked) {
                if (cell.lock == LockType.CHAIN) brokenChains += pos else brokenPadlocks += pos
                changes[pos] = cell.copy(lock = null, lockHp = 0)
            } else if (cell.piece?.piece is Piece.Envelope && pos !in envelopesOpened) {
                envelopesOpened += pos
                changes[pos] = cell.copy(piece = null)
            }
        }

        return Damage(
            board = board.withAll(changes),
            damagedLocks = damagedLocks,
            brokenChains = brokenChains,
            brokenPadlocks = brokenPadlocks,
            brokenTiles = brokenTiles,
            damagedTiles = damagedTiles,
            envelopesOpened = envelopesOpened
        )
    }
}
