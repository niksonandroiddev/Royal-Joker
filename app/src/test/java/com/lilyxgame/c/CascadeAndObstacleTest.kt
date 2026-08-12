package com.lilyxgame.c

import com.lilyxgame.c.TestBoards.p
import com.lilyxgame.c.TestBoards.withLock
import com.lilyxgame.c.TestBoards.withTile
import com.lilyxgame.c.game.engine.CascadeResolver
import com.lilyxgame.c.game.engine.IdGen
import com.lilyxgame.c.game.engine.JewelGenerator
import com.lilyxgame.c.game.engine.ObstacleEngine
import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.LockType
import com.lilyxgame.c.game.model.Piece
import com.lilyxgame.c.game.model.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CascadeAndObstacleTest {

    private fun generator() = JewelGenerator(
        listOf(JewelColor.RUBY, JewelColor.SAPPHIRE, JewelColor.TOPAZ, JewelColor.EMERALD),
        Random(7)
    )

    @Test
    fun `gravity pulls pieces down and refills from the top`() {
        val board = TestBoards.build(
            listOf(
                "rstrste",
                ".......",
                "rstrste",
                ".......",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste"
            )
        )
        val idBefore = board[p(0, 0)].piece!!.id
        val result = CascadeResolver.applyGravity(board, generator(), IdGen(90000))

        // Every cell is filled afterwards.
        result.board.forEach { _, cell -> assertTrue(cell.piece != null) }
        // The old (0,0) piece fell two rows.
        val moved = result.moves[idBefore]
        assertEquals(p(0, 0) to p(0, 2), moved)
        // 14 empty cells refilled.
        assertEquals(14, result.spawns.size)
        // Spawns land in the top rows.
        assertTrue(result.spawns.keys.all { it.row <= 1 })
    }

    @Test
    fun `locked cells anchor their pieces while others fall past`() {
        var board = TestBoards.build(
            listOf(
                "rstrste",
                ".......",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "......."
            )
        )
        board = board.withLock(p(0, 3), LockType.PADLOCK)
        val lockedId = board[p(0, 3)].piece!!.id
        val result = CascadeResolver.applyGravity(board, generator(), IdGen(91000))
        // The locked piece did not move.
        assertNull(result.moves[lockedId])
        assertEquals(lockedId, result.board[p(0, 3)].piece!!.id)
        // Bottom row got filled by falling pieces.
        assertTrue(result.board[p(0, 7)].piece != null)
    }

    @Test
    fun `cascade clusters of six or more are detected`() {
        val board = TestBoards.build(
            listOf(
                "rrrstse",
                "rrrtset",
                "stststs",
                "eaeaeae",
                "stststs",
                "eaeaeae",
                "stststs",
                "eaeaeae"
            )
        )
        val clusters = CascadeResolver.findCascadeClusters(board)
        assertEquals(1, clusters.size)
        assertEquals(6, clusters.first().size)
        assertTrue(p(0, 0) in clusters.first())
    }

    @Test
    fun `chests at the bottom row are ready for delivery`() {
        val board = TestBoards.build(
            listOf(
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rsXrste"
            )
        )
        assertEquals(setOf(p(2, 7)), CascadeResolver.chestsAtBottom(board))
    }

    @Test
    fun `cracked tiles lose hp from clears and break from blasts`() {
        var board = TestBoards.build(
            listOf(
                "rstrste", "rstrste", "rstrste", "rstrste",
                "rstrste", "rstrste", "rstrste", "rstrste"
            )
        )
        board = board.withTile(p(1, 1), 2).withTile(p(3, 3), 1)

        val damage = ObstacleEngine.applyDamage(
            board,
            cleared = setOf(p(1, 1), p(3, 3)),
            blasted = emptySet()
        )
        assertTrue(p(1, 1) in damage.damagedTiles)   // 2 -> 1
        assertTrue(p(3, 3) in damage.brokenTiles)    // 1 -> 0
        assertEquals(1, damage.board[p(1, 1)].tileHp)

        // A blast removes both layers at once.
        val blastDamage = ObstacleEngine.applyDamage(
            damage.board.withTile(p(5, 5), 2),
            cleared = setOf(p(5, 5)),
            blasted = setOf(p(5, 5))
        )
        assertTrue(p(5, 5) in blastDamage.brokenTiles)
    }

    @Test
    fun `chains break from one adjacent clear and padlocks need two hits`() {
        var board = TestBoards.build(
            listOf(
                "rstrste", "rstrste", "rstrste", "rstrste",
                "rstrste", "rstrste", "rstrste", "rstrste"
            )
        )
        board = board.withLock(p(2, 2), LockType.CHAIN).withLock(p(4, 4), LockType.PADLOCK)

        val damage = ObstacleEngine.applyDamage(
            board,
            cleared = setOf(p(2, 3), p(4, 3)),
            blasted = emptySet()
        )
        assertTrue(p(2, 2) in damage.brokenChains)
        assertFalse(p(4, 4) in damage.brokenPadlocks)
        // Two simultaneous adjacent clears open a padlock in one move.
        val twoHits = ObstacleEngine.applyDamage(
            board,
            cleared = setOf(p(4, 3), p(4, 5)),
            blasted = emptySet()
        )
        assertTrue(p(4, 4) in twoHits.brokenPadlocks)

        val oneHit = ObstacleEngine.applyDamage(
            board,
            cleared = setOf(p(4, 3)),
            blasted = emptySet()
        )
        assertTrue(p(4, 4) in oneHit.damagedLocks)
        assertEquals(1, oneHit.board[p(4, 4)].lockHp)
    }

    @Test
    fun `envelopes open from adjacent clears and direct blasts`() {
        val board = TestBoards.build(
            listOf(
                "rstrste",
                "rsVrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstVste",
                "rstrste",
                "rstrste"
            )
        )
        val adjacent = ObstacleEngine.applyDamage(board, setOf(p(2, 0)), emptySet())
        assertEquals(setOf(p(2, 1)), adjacent.envelopesOpened)
        assertNull(adjacent.board[p(2, 1)].piece)

        val blasted = ObstacleEngine.applyDamage(board, emptySet(), setOf(p(3, 5)))
        assertEquals(setOf(p(3, 5)), blasted.envelopesOpened)
    }

    @Test
    fun `direct blast destroys a padlock outright`() {
        var board = TestBoards.build(
            listOf(
                "rstrste", "rstrste", "rstrste", "rstrste",
                "rstrste", "rstrste", "rstrste", "rstrste"
            )
        )
        board = board.withLock(p(3, 3), LockType.PADLOCK)
        val damage = ObstacleEngine.applyDamage(board, emptySet(), setOf(p(3, 3)))
        assertTrue(p(3, 3) in damage.brokenPadlocks)
        assertFalse(damage.board[p(3, 3)].isLocked)
    }
}
