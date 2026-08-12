package com.lilyxgame.c

import com.lilyxgame.c.TestBoards.p
import com.lilyxgame.c.game.engine.SpecialEngine
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.Position
import com.lilyxgame.c.game.model.SpecialType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpecialEngineTest {

    @Test
    fun `bomb clears a 3x3 area`() {
        val board = TestBoards.build(
            listOf(
                "rstrste",
                "rstrste",
                "rsBrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste"
            )
        )
        val detonation = SpecialEngine.detonate(board, p(2, 2))!!
        assertEquals(setOf(SpecialType.CARD_BOMB), detonation.consumed.values.toSet())
        val expected = mutableSetOf<Position>()
        for (row in 1..3) for (col in 1..3) expected += p(col, row)
        assertTrue(detonation.hits.containsAll(expected))
        assertNull(detonation.comboName)
    }

    @Test
    fun `crown clears its full row and column`() {
        val board = TestBoards.build(
            listOf(
                "rstrste",
                "rstrste",
                "rsCrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste"
            )
        )
        val detonation = SpecialEngine.detonate(board, p(2, 2))!!
        for (col in 0 until board.cols) assertTrue(p(col, 2) in detonation.hits)
        for (row in 0 until board.rows) assertTrue(p(2, row) in detonation.hits)
    }

    @Test
    fun `two adjacent bombs fuse into twin bombs`() {
        val board = TestBoards.build(
            listOf(
                "rstrste",
                "rstrste",
                "rsBBste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste"
            )
        )
        val detonation = SpecialEngine.detonate(board, p(2, 2))!!
        assertEquals("TWIN CARD BOMBS", detonation.comboName)
        assertEquals(2, detonation.consumed.size)
        // 5x5 around the tapped bomb.
        assertTrue(p(0, 0) in detonation.hits)
        assertTrue(p(4, 4) in detonation.hits)
    }

    @Test
    fun `prism clears the most common color`() {
        val board = TestBoards.build(
            listOf(
                "rrrrrrr",
                "sssssss",
                "tPtttst",
                "eeeeees",
                "sssssss",
                "eeeeeee",
                "ttttttt",
                "rrrrrrr"
            )
        )
        // Sapphire is most common (7+7+2 = 16).
        val detonation = SpecialEngine.detonate(board, p(1, 2))!!
        val topColor = SpecialEngine.topColors(board, 1).first()
        assertEquals(JewelColor.SAPPHIRE, topColor)
        for (col in 0 until board.cols) {
            assertTrue(p(col, 1) in detonation.hits)
            assertTrue(p(col, 4) in detonation.hits)
        }
    }

    @Test
    fun `blast chain-reacts through other specials`() {
        val board = TestBoards.build(
            listOf(
                "rstrste",
                "rstrste",
                "rsBrste",
                "rstCste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste"
            )
        )
        // Bomb at (2,2) and crown at (3,3) are adjacent -> they fuse as a combo.
        val combo = SpecialEngine.detonate(board, p(2, 2))!!
        assertEquals("CROWNED EXPLOSION", combo.comboName)

        // Distant special caught in a crown's line detonates as a chain reaction.
        val chainBoard = TestBoards.build(
            listOf(
                "rstrste",
                "rstrste",
                "rsCrste",
                "rstrste",
                "rstrste",
                "rsBrste",
                "rstrste",
                "rstrste"
            )
        )
        val detonation = SpecialEngine.detonate(chainBoard, p(2, 2))!!
        assertEquals(2, detonation.consumed.size)
        assertTrue(SpecialType.CARD_BOMB in detonation.consumed.values)
        // The bomb's 3x3 is included.
        assertTrue(p(1, 4) in detonation.hits)
    }

    @Test
    fun `two prisms clear the whole board`() {
        val board = TestBoards.build(
            listOf(
                "rstrste",
                "rPPrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste",
                "rstrste"
            )
        )
        val detonation = SpecialEngine.detonate(board, p(1, 1))!!
        assertEquals("GRAND MASQUERADE", detonation.comboName)
        assertEquals(board.cols * board.rows, detonation.hits.size)
    }

    @Test
    fun `detonating a plain jewel returns null`() {
        val board = TestBoards.build(
            listOf(
                "rstrste", "rstrste", "rstrste", "rstrste",
                "rstrste", "rstrste", "rstrste", "rstrste"
            )
        )
        assertNull(SpecialEngine.detonate(board, p(0, 0)))
        assertNotNull(SpecialEngine.topColors(board, 1).firstOrNull())
    }
}
