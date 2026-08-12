package com.lilyxgame.c

import com.lilyxgame.c.TestBoards.p
import com.lilyxgame.c.game.engine.BoardStep
import com.lilyxgame.c.game.engine.GameEngine
import com.lilyxgame.c.game.engine.MoveFinder
import com.lilyxgame.c.game.engine.ObjectiveEngine
import com.lilyxgame.c.game.engine.ScoreEngine
import com.lilyxgame.c.game.engine.MoveEvents
import com.lilyxgame.c.game.level.Levels
import com.lilyxgame.c.game.level.Objective
import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.Piece
import com.lilyxgame.c.game.model.SpecialType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    private fun engine(levelId: Int = 1, seed: Long = 11L) = GameEngine(Levels.byId(levelId), seed)

    @Test
    fun `every level creates a board with an opening move`() {
        for (level in Levels.all) {
            val board = GameEngine(level, seed = level.id * 31L).createBoard()
            assertTrue("Level ${level.id} must open with a move", MoveFinder.hasAnyMove(board))
            // And never opens with an instant cascade.
            assertTrue(
                "Level ${level.id} must not start with cascades",
                com.lilyxgame.c.game.engine.CascadeResolver.findCascadeClusters(board).isEmpty()
            )
        }
    }

    @Test
    fun `level layouts place their obstacles`() {
        val engine16 = engine(16)
        val board = engine16.createBoard()
        assertEquals(1, board.countPieces { it is Piece.Chest })

        val engine13 = engine(13)
        assertEquals(5, engine13.createBoard().countLocks(com.lilyxgame.c.game.model.LockType.PADLOCK))
    }

    @Test
    fun `resolving a chain clears it and pays score`() {
        val gameEngine = engine()
        val board = TestBoards.build(
            listOf(
                "rrrsste",
                "tessste",
                "seteste",
                "esetste",
                "seteste",
                "esetste",
                "seteste",
                "esetste"
            )
        )
        val path = listOf(p(0, 0), p(1, 0), p(2, 0))
        val resolution = gameEngine.resolveChain(board, path, closedLoop = false)!!
        assertEquals(3, resolution.events.chainLength)
        assertEquals(3, resolution.events.jewelsCleared[JewelColor.RUBY])
        assertTrue(resolution.events.scoreGained >= ScoreEngine.chainScore(3))
        // First step is the clear of exactly the path.
        val clear = resolution.steps.first() as BoardStep.Clear
        assertEquals(path.toSet(), clear.positions)
        // Board is full again after gravity.
        resolution.finalBoard.forEach { _, cell -> assertNotNull(cell.piece) }
    }

    @Test
    fun `five-chain forges a bomb at the release cell`() {
        val gameEngine = engine()
        val board = TestBoards.build(
            listOf(
                "rrrrrte",
                "tessste",
                "seteste",
                "esetste",
                "seteste",
                "esetste",
                "seteste",
                "esetste"
            )
        )
        val path = (0..4).map { p(it, 0) }
        val resolution = gameEngine.resolveChain(board, path, closedLoop = false)!!
        assertEquals(1, resolution.events.specialsCreated[SpecialType.CARD_BOMB])
        val spawn = resolution.steps.filterIsInstance<BoardStep.SpecialSpawn>().single()
        assertEquals(p(4, 0), spawn.position)
        assertEquals(SpecialType.CARD_BOMB, spawn.type)
        // The special then falls with gravity but survives on the board.
        assertEquals(1, resolution.finalBoard.countPieces {
            it is Piece.Special && it.type == SpecialType.CARD_BOMB
        })
    }

    @Test
    fun `invalid chain returns null`() {
        val gameEngine = engine()
        val board = gameEngine.createBoard()
        assertNull(gameEngine.resolveChain(board, listOf(p(0, 0)), false))
    }

    @Test
    fun `tapping a special detonates it and costs pieces`() {
        val gameEngine = engine()
        val board = TestBoards.build(
            listOf(
                "rstrste",
                "rsBsste",
                "tstrste",
                "stsrste",
                "tstrste",
                "stsrste",
                "tstrste",
                "stsrste"
            )
        )
        val resolution = gameEngine.resolveSpecialTap(board, p(2, 1))!!
        assertEquals(1, resolution.events.specialsActivated[SpecialType.CARD_BOMB])
        assertTrue(resolution.events.totalJewelsCleared >= 6)
    }

    @Test
    fun `deadlocked board is reshuffled after a move`() {
        val gameEngine = engine()
        val shuffled = gameEngine.shuffleFreeJewels(TestBoards.noMovesBoard())
        assertTrue(MoveFinder.hasAnyMove(shuffled))
    }

    @Test
    fun `chest on the bottom row is delivered during gravity`() {
        val gameEngine = engine()
        val board = TestBoards.build(
            listOf(
                "rrrsste",
                "tessste",
                "seteste",
                "esetste",
                "seteste",
                "esetste",
                "seteste",
                "Xsetste"
            )
        )
        val resolution = gameEngine.resolveChain(board, listOf(p(0, 0), p(1, 0), p(2, 0)), false)!!
        assertEquals(1, resolution.events.chestsDelivered)
        assertTrue(resolution.steps.any { it is BoardStep.ChestDelivered })
        assertEquals(0, resolution.finalBoard.countPieces { it is Piece.Chest })
    }

    @Test
    fun `showtime converts jewels into specials`() {
        val gameEngine = engine()
        val board = gameEngine.createBoard()
        val resolution = gameEngine.resolveShowtime(board)
        assertEquals(3, resolution.events.totalSpecialsCreated)
        assertTrue(resolution.events.totalJewelsCleared > 0)
    }

    @Test
    fun `hammer clears one cell and key opens one lock`() {
        val gameEngine = engine()
        var board = TestBoards.noMovesBoard()
        val hammered = gameEngine.applyHammer(board, p(0, 0))!!
        assertEquals(1, hammered.events.jewelsCleared[JewelColor.RUBY])

        board = with(TestBoards) {
            board.withLock(p(3, 3), com.lilyxgame.c.game.model.LockType.PADLOCK)
        }
        val keyed = gameEngine.applyKey(board, p(3, 3))!!
        assertEquals(1, keyed.events.locksOpened)
        assertTrue(!keyed.finalBoard[p(3, 3)].isLocked)
        // Key on an unlocked cell does nothing (booster must not be wasted).
        assertNull(gameEngine.applyKey(keyed.finalBoard, p(3, 3)))
    }

    @Test
    fun `color fan sweeps a whole color`() {
        val gameEngine = engine()
        val board = TestBoards.noMovesBoard()
        val expected = board.countPieces { it is Piece.Jewel && it.color == JewelColor.RUBY }
        val resolution = gameEngine.applyColorFan(board, JewelColor.RUBY)!!
        // Refill cascades may clear a few more, but never fewer.
        assertTrue((resolution.events.jewelsCleared[JewelColor.RUBY] ?: 0) >= expected)
    }

    @Test
    fun `objective engine tracks progress and completion`() {
        val objectives = ObjectiveEngine(
            listOf(
                Objective.CollectJewels(JewelColor.RUBY, 5),
                Objective.ReachScore(1000),
                Objective.ActivateShowtime(1)
            )
        )
        val events = MoveEvents()
        events.addJewel(JewelColor.RUBY, 3)
        objectives.onEvents(events, totalScore = 400)
        assertTrue(!objectives.allComplete)
        assertEquals(3, objectives.statuses()[0].progress)

        val more = MoveEvents()
        more.addJewel(JewelColor.RUBY, 9)
        objectives.onEvents(more, totalScore = 1200)
        objectives.onShowtime()
        assertTrue(objectives.allComplete)
        assertEquals(5, objectives.statuses()[0].progress) // capped at target
    }

    @Test
    fun `score rules behave`() {
        assertEquals(30, ScoreEngine.chainScore(3))
        assertTrue(ScoreEngine.chainScore(8) > ScoreEngine.chainScore(5))
        assertEquals(0, ScoreEngine.starsFor(99999, Triple(100, 200, 300), objectivesComplete = false))
        assertEquals(1, ScoreEngine.starsFor(150, Triple(100, 200, 300), true))
        assertEquals(2, ScoreEngine.starsFor(250, Triple(100, 200, 300), true))
        assertEquals(3, ScoreEngine.starsFor(300, Triple(100, 200, 300), true))
        assertEquals(1.0, ScoreEngine.cascadeMultiplier(0), 0.001)
        assertTrue(ScoreEngine.cascadeMultiplier(3) > ScoreEngine.cascadeMultiplier(1))
    }
}
