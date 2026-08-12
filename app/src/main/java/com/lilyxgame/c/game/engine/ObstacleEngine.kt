package com.lilyxgame.c.game.engine

import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.Cell
import com.lilyxgame.c.game.model.LockType
import com.lilyxgame.c.game.model.Piece
import com.lilyxgame.c.game.model.Position

/**
 * Damage rules for the vault's obstacles.
 *
 *  - Cracked tiles lose 1 hp when a piece is cleared on them, 2 hp under a blast.
 *  - Chains (1 hp) and padlocks (2 hp) lose 1 hp per orthogonally adjacent clear;
 *    a direct blast destroys the lock outright.
 *  - Envelopes open from one adjacent clear or any blast.
 */
object ObstacleEngine {

    data class Damage(
        val board: Board,
        /** Locks that took damage but survived (wobble them). */
        val damagedLocks: Set<Position>,
        /** Locks fully destroyed. */
        val brokenChains: Set<Position>,
        val brokenPadlocks: Set<Position>,
        /** Cracked tiles fully destroyed. */
        val brokenTiles: Set<Position>,
        /** Cracked tiles damaged but still present. */
        val damagedTiles: Set<Position>,
        /** Envelopes that popped open. */
        val envelopesOpened: Set<Position>
    ) {
        val any: Boolean
            get() = damagedLocks.isNotEmpty() || brokenChains.isNotEmpty() ||
                brokenPadlocks.isNotEmpty() || brokenTiles.isNotEmpty() ||
                damagedTiles.isNotEmpty() || envelopesOpened.isNotEmpty()
    }

    /**
     * @param cleared cells whose piece was just cleared (chain members or blast victims)
     * @param blasted cells directly struck by a special blast
     */
    fun applyDamage(board: Board, cleared: Set<Position>, blasted: Set<Position>): Damage {
        val changes = mutableMapOf<Position, Cell>()
        fun current(pos: Position): Cell = changes[pos] ?: board[pos]

        val damagedLocks = mutableSetOf<Position>()
        val brokenChains = mutableSetOf<Position>()
        val brokenPadlocks = mutableSetOf<Position>()
        val brokenTiles = mutableSetOf<Position>()
        val damagedTiles = mutableSetOf<Position>()
        val envelopesOpened = mutableSetOf<Position>()

        // 1. Cracked tiles under cleared pieces / blasts.
        for (pos in cleared + blasted) {
            val cell = current(pos)
            if (cell.tileHp > 0) {
                val hit = if (pos in blasted) 2 else 1
                val hp = (cell.tileHp - hit).coerceAtLeast(0)
                changes[pos] = current(pos).copy(tileHp = hp)
                if (hp == 0) brokenTiles += pos else damagedTiles += pos
            }
        }

        // 2. Locks and envelopes hit by adjacency. Each neighboring cleared cell
        //    contributes one hit, so a padlock between two cleared jewels opens at once.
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

        // 3. Direct blast on locked cells / envelopes not adjacent to a clear.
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
