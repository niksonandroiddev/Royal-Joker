package com.lilyxgame.c

import com.lilyxgame.c.TestBoards.p
import com.lilyxgame.c.game.engine.ChainValidator
import com.lilyxgame.c.game.engine.LinkResult
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.SpecialType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChainValidatorTest {

    private val board = TestBoards.build(
        listOf(
            "rrrssst",
            "rstseat",
            "ttWsear",
            "eeesRar",
            "aaatssr",
            "rstestr",
            "rstasat",
            "rstrsat"
        )
    )

    @Test
    fun `extends to adjacent same color`() {
        val result = ChainValidator.evaluate(board, listOf(p(0, 0)), p(1, 0))
        assertEquals(LinkResult.EXTEND, result)
    }

    @Test
    fun `extends diagonally`() {
        // (0,0) ruby, (1,1) sapphire is not ruby; use (2,0) r then diagonal (1,1)? not ruby.
        // Row 0: r r r; row 1: r s t -> (0,1) is ruby, diagonal from (1,0).
        assertEquals(LinkResult.EXTEND, ChainValidator.evaluate(board, listOf(p(1, 0)), p(0, 1)))
    }

    @Test
    fun `rejects different color`() {
        // (1,0) is ruby, (1,1) is sapphire.
        assertEquals(LinkResult.REJECT, ChainValidator.evaluate(board, listOf(p(1, 0)), p(1, 1)))
    }

    @Test
    fun `rejects non-adjacent cell`() {
        assertEquals(LinkResult.REJECT, ChainValidator.evaluate(board, listOf(p(0, 0)), p(4, 0)))
    }

    @Test
    fun `detects backtrack to previous jewel`() {
        val path = listOf(p(0, 0), p(1, 0))
        assertEquals(LinkResult.BACKTRACK, ChainValidator.evaluate(board, path, p(0, 0)))
    }

    @Test
    fun `wild joins any chain and any color can follow a wild`() {
        // (2,2) is a wild; (2,1) is 't' topaz; (3,2) is 's'.
        val toWild = ChainValidator.evaluate(board, listOf(p(2, 1)), p(2, 2))
        assertEquals(LinkResult.EXTEND, toWild)
        // Chain of topaz + wild: next must still match topaz (or be wild).
        val afterWild = ChainValidator.evaluate(board, listOf(p(2, 1), p(2, 2)), p(1, 2))
        assertEquals(LinkResult.EXTEND, afterWild) // (1,2) is 't'
    }

    @Test
    fun `locked jewel cannot join`() {
        // (4,3) is 'R' = chained ruby; neighbor (5,3) is 'a', (3,3)? 's'... use ruby neighbor (4,4)? 's'.
        // (5,2) 'a'? row2 = t t W s e a r → (5,2)='a'; (4,3)='R' locked.
        assertFalse(ChainValidator.startChain(board, p(4, 3)))
        assertEquals(
            LinkResult.REJECT,
            ChainValidator.evaluate(board, listOf(p(5, 4)), p(4, 3))
        )
    }

    @Test
    fun `chain needs three members and one colored jewel`() {
        assertFalse(ChainValidator.isValidChain(board, listOf(p(0, 0), p(1, 0))))
        assertTrue(ChainValidator.isValidChain(board, listOf(p(0, 0), p(1, 0), p(2, 0))))
    }

    @Test
    fun `loop closes only with a ring of six`() {
        val loopBoard = TestBoards.build(
            listOf(
                "rrrsss!",
                "rtrseat",
                "rrrsear",
                "eeetaar",
                "aaatsst",
                "rstestt",
                "rstasat",
                "rstrsat"
            ).map { it.replace('!', 't') }
        )
        // Ring around (1,1): (0,0)(1,0)(2,0)(2,1)(2,2)(1,2)(0,2)(0,1) all ruby.
        val ring = listOf(p(0, 0), p(1, 0), p(2, 0), p(2, 1), p(2, 2), p(1, 2), p(0, 2), p(0, 1))
        val result = ChainValidator.evaluate(loopBoard, ring, p(0, 0))
        assertEquals(LinkResult.CLOSE_LOOP, result)

        // A short hook back is rejected.
        val short = listOf(p(0, 0), p(1, 0), p(2, 0), p(2, 1))
        assertEquals(LinkResult.REJECT, ChainValidator.evaluate(loopBoard, short, p(1, 0)))
    }

    @Test
    fun `special creation thresholds`() {
        assertNull(ChainValidator.specialFor(4, closedLoop = false))
        assertEquals(SpecialType.CARD_BOMB, ChainValidator.specialFor(5, false))
        assertEquals(SpecialType.CROWN_CLEAR, ChainValidator.specialFor(6, false))
        assertEquals(SpecialType.CROWN_CLEAR, ChainValidator.specialFor(7, false))
        assertEquals(SpecialType.JOKER_WILD, ChainValidator.specialFor(8, false))
        assertEquals(SpecialType.RAINBOW_PRISM, ChainValidator.specialFor(6, true))
    }

    @Test
    fun `chain color is the non-wild color`() {
        assertEquals(JewelColor.TOPAZ, ChainValidator.chainColor(board, listOf(p(2, 1), p(2, 2))))
        assertNull(ChainValidator.chainColor(board, listOf(p(2, 2))))
    }
}
