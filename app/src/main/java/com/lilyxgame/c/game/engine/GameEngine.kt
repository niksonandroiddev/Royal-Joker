package com.lilyxgame.c.game.engine

import com.lilyxgame.c.game.level.LevelConfig
import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.Cell
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.Piece
import com.lilyxgame.c.game.model.PieceInstance
import com.lilyxgame.c.game.model.Position
import com.lilyxgame.c.game.model.SpecialType
import kotlin.random.Random

/**
 * Orchestrates one level's board: resolves player actions into an ordered list of
 * [BoardStep]s the UI can replay, plus [MoveEvents] for scoring, objectives,
 * meter, achievements and collection. Pure Kotlin, deterministic under a seed.
 */
class GameEngine(
    val level: LevelConfig,
    seed: Long = Random.nextLong()
) {
    val rng = Random(seed)
    private val idGen = IdGen()
    private val generator = JewelGenerator(level.colors, rng)

    data class Resolution(
        val steps: List<BoardStep>,
        val events: MoveEvents,
        val finalBoard: Board
    )

    fun createBoard(): Board = BoardFactory.create(level, generator, idGen, rng)

    // ------------------------------------------------------------------ chains

    /**
     * Resolve a released chain. [path] holds distinct selected cells in order;
     * [closedLoop] is true when the drag closed a ring.
     */
    fun resolveChain(board: Board, path: List<Position>, closedLoop: Boolean): Resolution? {
        if (!ChainValidator.isValidChain(board, path)) return null
        val steps = mutableListOf<BoardStep>()
        val events = MoveEvents()
        events.chainLength = path.size
        events.closedLoop = closedLoop

        val specialType = ChainValidator.specialFor(path.size, closedLoop)
        val spawnPos = path.last()
        val chainColor = ChainValidator.chainColor(board, path)

        val scoreAt = mutableMapOf<Position, Int>()
        path.forEachIndexed { i, pos ->
            scoreAt[pos] = ScoreEngine.BASE_JEWEL + (i - 2).coerceAtLeast(0) * 5
        }
        var gained = ScoreEngine.chainScore(path.size)

        for (pos in path) {
            val piece = board[pos].piece?.piece
            when (piece) {
                is Piece.Jewel -> events.addJewel(piece.color)
                is Piece.Special -> events.addSpecialActivated(piece.type)
                else -> {}
            }
        }

        var next = board.withAll(path.associateWith { board[it].copy(piece = null) })
        steps += BoardStep.Clear(
            positions = path.toSet(),
            scoreAt = scoreAt,
            flair = ScoreEngine.flairFor(path.size, 0, combo = false),
            comboLabel = null,
            cascadeDepth = 0,
            epicenters = emptySet(),
            boardAfter = next
        )

        if (specialType != null) {
            gained += ScoreEngine.creationBonus(specialType)
            events.addSpecialCreated(specialType)
            events.meterGained += ScoreEngine.METER_SPECIAL_CREATED
            val special = PieceInstance(idGen.next(), Piece.Special(specialType, chainColor))
            next = next.with(spawnPos, next[spawnPos].copy(piece = special))
            steps += BoardStep.SpecialSpawn(spawnPos, specialType, next)
        }

        events.scoreGained += gained
        events.meterGained += ScoreEngine.meterForChain(path.size)

        val finalBoard = afterClear(next, path.toSet(), emptySet(), steps, events, 0)
        return Resolution(steps, events, ensureMovesAvailable(finalBoard, steps, events))
    }

    // ---------------------------------------------------------------- specials

    /** Tap a bomb/crown/prism (or a joker: it mimics a neighbor color) to detonate it. */
    fun resolveSpecialTap(board: Board, pos: Position): Resolution? {
        val detonation = SpecialEngine.detonate(board, pos) ?: return null
        val steps = mutableListOf<BoardStep>()
        val events = MoveEvents()

        val (resolutionBoard, cleared) = clearHits(board, detonation, steps, events, cascadeDepth = 0)
        val finalBoard = afterClear(resolutionBoard, cleared, detonation.hits, steps, events, 0)
        return Resolution(steps, events, ensureMovesAvailable(finalBoard, steps, events))
    }

    private fun clearHits(
        board: Board,
        detonation: SpecialEngine.Detonation,
        steps: MutableList<BoardStep>,
        events: MoveEvents,
        cascadeDepth: Int
    ): Pair<Board, Set<Position>> {
        val cleared = mutableSetOf<Position>()
        val scoreAt = mutableMapOf<Position, Int>()
        var gained = 0
        val multiplier = ScoreEngine.cascadeMultiplier(cascadeDepth)

        for (hit in detonation.hits) {
            val cell = board[hit]
            val piece = cell.piece?.piece ?: continue
            when {
                hit in detonation.consumed -> {
                    cleared += hit
                    val bonus = ScoreEngine.specialBonus(detonation.consumed.getValue(hit))
                    scoreAt[hit] = bonus
                    gained += bonus
                    events.addSpecialActivated(detonation.consumed.getValue(hit))
                }

                cell.isLocked -> {} // lock takes the blast; the piece survives

                piece is Piece.Jewel -> {
                    cleared += hit
                    events.addJewel(piece.color)
                    val value = (ScoreEngine.BLAST_JEWEL * multiplier).toInt()
                    scoreAt[hit] = value
                    gained += value
                }

                piece is Piece.Special -> {
                    // A wild swept up by a blast simply pops.
                    cleared += hit
                    val value = (ScoreEngine.BLAST_JEWEL * multiplier).toInt()
                    scoreAt[hit] = value
                    gained += value
                }

                else -> {} // chests and envelopes are handled by the obstacle engine
            }
        }

        if (detonation.isCombo) {
            gained += ScoreEngine.COMBO_BONUS
            events.combosPerformed += 1
            detonation.comboName?.let { events.comboNames += it }
            events.meterGained += ScoreEngine.METER_COMBO
        }
        events.meterGained += detonation.consumed.size * ScoreEngine.METER_SPECIAL_ACTIVATED
        events.scoreGained += gained

        val flair = when {
            detonation.isCombo -> ClearFlair.SPECTACULAR
            detonation.consumed.size > 1 -> ClearFlair.AMAZING
            else -> ClearFlair.GREAT
        }

        val next = board.withAll(cleared.associateWith { board[it].copy(piece = null) })
        steps += BoardStep.Clear(
            positions = cleared,
            scoreAt = scoreAt,
            flair = flair,
            comboLabel = detonation.comboName,
            cascadeDepth = cascadeDepth,
            epicenters = detonation.epicenters,
            boardAfter = next
        )
        return next to cleared
    }

    // ------------------------------------------------------------ the pipeline

    /**
     * Everything that follows a clear: obstacle damage, gravity + refill,
     * chest delivery and cascading auto-clears.
     */
    private fun afterClear(
        start: Board,
        cleared: Set<Position>,
        blasted: Set<Position>,
        steps: MutableList<BoardStep>,
        events: MoveEvents,
        cascadeDepth: Int
    ): Board {
        var board = start

        // 1. Obstacles react.
        val damage = ObstacleEngine.applyDamage(board, cleared, blasted)
        if (damage.any) {
            board = damage.board
            events.tilesBroken += damage.brokenTiles.size
            events.chainsBroken += damage.brokenChains.size
            events.locksOpened += damage.brokenPadlocks.size
            events.envelopesOpened += damage.envelopesOpened.size
            val obstaclesBroken = damage.brokenTiles.size + damage.brokenChains.size + damage.brokenPadlocks.size
            events.scoreGained += obstaclesBroken * ScoreEngine.OBSTACLE_SCORE +
                damage.envelopesOpened.size * ScoreEngine.ENVELOPE_SCORE
            events.meterGained += (obstaclesBroken + damage.envelopesOpened.size) * ScoreEngine.METER_OBSTACLE

            if (damage.damagedLocks.isNotEmpty() || damage.damagedTiles.isNotEmpty() ||
                damage.brokenChains.isNotEmpty() || damage.brokenPadlocks.isNotEmpty() ||
                damage.brokenTiles.isNotEmpty()
            ) {
                steps += BoardStep.ObstacleHit(
                    damaged = damage.damagedLocks + damage.damagedTiles,
                    broken = damage.brokenChains + damage.brokenPadlocks,
                    brokenTiles = damage.brokenTiles,
                    boardAfter = board
                )
            }
            if (damage.envelopesOpened.isNotEmpty()) {
                steps += BoardStep.EnvelopeOpened(damage.envelopesOpened, board)
            }
        }

        // 2. Gravity, refill and chest delivery.
        board = runGravity(board, steps, events)

        // 3. Cascades: big same-color clusters formed by the refill auto-clear.
        if (cascadeDepth < 8) {
            val clusters = CascadeResolver.findCascadeClusters(board)
            if (clusters.isNotEmpty()) {
                val union = clusters.flatten().toSet()
                val depth = cascadeDepth + 1
                val multiplier = ScoreEngine.cascadeMultiplier(depth)
                val scoreAt = mutableMapOf<Position, Int>()
                var gained = 0
                for (pos in union) {
                    (board[pos].piece?.piece as? Piece.Jewel)?.let { events.addJewel(it.color) }
                    val value = (ScoreEngine.BASE_JEWEL * multiplier).toInt()
                    scoreAt[pos] = value
                    gained += value
                }
                events.cascades += 1
                events.scoreGained += gained
                events.meterGained += ScoreEngine.METER_CASCADE

                val next = board.withAll(union.associateWith { board[it].copy(piece = null) })
                steps += BoardStep.Clear(
                    positions = union,
                    scoreAt = scoreAt,
                    flair = ScoreEngine.flairFor(0, depth, combo = false),
                    comboLabel = "CASCADE ×$depth",
                    cascadeDepth = depth,
                    epicenters = emptySet(),
                    boardAfter = next
                )
                return afterClear(next, union, emptySet(), steps, events, depth)
            }
        }
        return board
    }

    private fun runGravity(start: Board, steps: MutableList<BoardStep>, events: MoveEvents): Board {
        var board = start
        var safety = 0
        while (safety++ < 12) {
            val gravity = CascadeResolver.applyGravity(board, generator, idGen)
            if (gravity.any) {
                board = gravity.board
                steps += BoardStep.Gravity(gravity.moves, gravity.spawns, board)
            }
            val chests = CascadeResolver.chestsAtBottom(board)
            if (chests.isEmpty()) break
            board = board.withAll(chests.associateWith { board[it].copy(piece = null) })
            events.chestsDelivered += chests.size
            events.scoreGained += chests.size * ScoreEngine.CHEST_SCORE
            events.meterGained += chests.size * ScoreEngine.METER_OBSTACLE
            steps += BoardStep.ChestDelivered(chests, board)
        }
        return board
    }

    private fun ensureMovesAvailable(
        start: Board,
        steps: MutableList<BoardStep>,
        events: MoveEvents
    ): Board {
        if (MoveFinder.hasAnyMove(start)) return start
        val shuffled = shuffleFreeJewels(start)
        events.boardShuffled = true
        steps += BoardStep.Shuffle(BoardStep.ShuffleReason.NO_MOVES, shuffled)
        return shuffled
    }

    /** Permute the free colored jewels until a move exists (obstacles stay put). */
    fun shuffleFreeJewels(board: Board): Board {
        val positions = mutableListOf<Position>()
        board.forEach { pos, cell ->
            if (!cell.isLocked && cell.piece?.piece is Piece.Jewel) positions += pos
        }
        repeat(24) {
            val pieces = positions.map { board[it].piece!! }.shuffled(rng)
            val candidate = board.withAll(
                positions.mapIndexed { i, pos -> pos to board[pos].copy(piece = pieces[i]) }.toMap()
            )
            if (MoveFinder.hasAnyMove(candidate)) return candidate
        }
        // Shuffling alone cannot help (degenerate palette); regenerate the jewels.
        val regenerated = board.withAll(
            positions.associateWith { pos ->
                board[pos].copy(piece = PieceInstance(idGen.next(), Piece.Jewel(generator.nextColor())))
            }
        )
        return if (MoveFinder.hasAnyMove(regenerated)) regenerated else board
    }

    // ---------------------------------------------------------------- showtime

    /**
     * Joker Showtime: transform a few jewels into specials, then the Joker plays an
     * automatic chain on the board's most common color.
     */
    fun resolveShowtime(board: Board): Resolution {
        val steps = mutableListOf<BoardStep>()
        val events = MoveEvents()
        var next = board

        val candidates = mutableListOf<Position>()
        next.forEach { pos, cell ->
            if (!cell.isLocked && cell.piece?.piece is Piece.Jewel) candidates += pos
        }
        val giftTypes = listOf(SpecialType.CARD_BOMB, SpecialType.CROWN_CLEAR, SpecialType.CARD_BOMB)
        val chosen = candidates.shuffled(rng).take(giftTypes.size)
        chosen.forEachIndexed { i, pos ->
            val origin = next.colorAt(pos)
            val special = PieceInstance(idGen.next(), Piece.Special(giftTypes[i], origin))
            next = next.with(pos, next[pos].copy(piece = special))
            steps += BoardStep.SpecialSpawn(pos, giftTypes[i], next)
            events.addSpecialCreated(giftTypes[i])
        }

        // The Joker's automatic chain: clear a handful of the most common color.
        val topColor = SpecialEngine.topColors(next, 1).firstOrNull()
        if (topColor != null) {
            val targets = SpecialEngine.allOfColors(next, listOf(topColor))
                .filter { it !in chosen }
                .sortedBy { it.row * next.cols + it.col }
                .take(9)
                .toSet()
            if (targets.isNotEmpty()) {
                val scoreAt = targets.associateWith { ScoreEngine.BLAST_JEWEL }
                var gained = 0
                for (pos in targets) {
                    (next[pos].piece?.piece as? Piece.Jewel)?.let { events.addJewel(it.color) }
                    gained += ScoreEngine.BLAST_JEWEL
                }
                events.scoreGained += gained
                next = next.withAll(targets.associateWith { next[it].copy(piece = null) })
                steps += BoardStep.Clear(
                    positions = targets,
                    scoreAt = scoreAt,
                    flair = ClearFlair.SPECTACULAR,
                    comboLabel = "SHOWTIME!",
                    cascadeDepth = 0,
                    epicenters = emptySet(),
                    boardAfter = next
                )
                next = afterClear(next, targets, emptySet(), steps, events, 0)
            }
        }

        return Resolution(steps, events, ensureMovesAvailable(next, steps, events))
    }

    // ---------------------------------------------------------------- boosters

    /** Royal Hammer: obliterate one cell (piece, lock and tile). Never a chest. */
    fun applyHammer(board: Board, pos: Position): Resolution? {
        val cell = board[pos]
        if (cell.piece == null && cell.lock == null && cell.tileHp == 0) return null
        if (cell.piece?.piece is Piece.Chest) return null
        val steps = mutableListOf<BoardStep>()
        val events = MoveEvents()

        val piece = cell.piece?.piece
        val cleared = if (piece != null && piece !is Piece.Envelope) setOf(pos) else emptySet()
        when (piece) {
            is Piece.Jewel -> events.addJewel(piece.color)
            is Piece.Special -> events.addSpecialActivated(piece.type)
            else -> {}
        }
        var next = board
        if (cleared.isNotEmpty()) {
            next = next.with(pos, next[pos].copy(piece = null, lock = null, lockHp = 0))
            events.scoreGained += ScoreEngine.BLAST_JEWEL
            steps += BoardStep.Clear(
                positions = cleared,
                scoreAt = mapOf(pos to ScoreEngine.BLAST_JEWEL),
                flair = ClearFlair.NORMAL,
                comboLabel = null,
                cascadeDepth = 0,
                epicenters = setOf(pos),
                boardAfter = next
            )
        }
        val finalBoard = afterClear(next, cleared, setOf(pos), steps, events, 0)
        return Resolution(steps, events, ensureMovesAvailable(finalBoard, steps, events))
    }

    /** Color Fan: sweep every free jewel of one color off the board. */
    fun applyColorFan(board: Board, color: JewelColor): Resolution? {
        val targets = SpecialEngine.allOfColors(board, listOf(color))
        if (targets.isEmpty()) return null
        val steps = mutableListOf<BoardStep>()
        val events = MoveEvents()
        val scoreAt = targets.associateWith { ScoreEngine.BLAST_JEWEL }
        events.scoreGained += targets.size * ScoreEngine.BLAST_JEWEL
        for (pos in targets) events.addJewel(color)

        val next = board.withAll(targets.associateWith { board[it].copy(piece = null) })
        steps += BoardStep.Clear(
            positions = targets,
            scoreAt = scoreAt,
            flair = ClearFlair.GREAT,
            comboLabel = null,
            cascadeDepth = 0,
            epicenters = emptySet(),
            boardAfter = next
        )
        val finalBoard = afterClear(next, targets, emptySet(), steps, events, 0)
        return Resolution(steps, events, ensureMovesAvailable(finalBoard, steps, events))
    }

    /** Golden Key: open one padlock without spending a move. */
    fun applyKey(board: Board, pos: Position): Resolution? {
        val cell = board[pos]
        if (!cell.isLocked) return null
        val steps = mutableListOf<BoardStep>()
        val events = MoveEvents()
        val next = board.with(pos, cell.copy(lock = null, lockHp = 0))
        if (cell.lock == com.lilyxgame.c.game.model.LockType.PADLOCK) events.locksOpened += 1
        else events.chainsBroken += 1
        events.scoreGained += ScoreEngine.OBSTACLE_SCORE
        steps += BoardStep.ObstacleHit(
            damaged = emptySet(),
            broken = setOf(pos),
            brokenTiles = emptySet(),
            boardAfter = next
        )
        return Resolution(steps, events, next)
    }

    /** Shuffle Cards: reshuffle the free jewels without losing a move. */
    fun applyShuffleBooster(board: Board): Resolution {
        val steps = mutableListOf<BoardStep>()
        val events = MoveEvents()
        val shuffled = shuffleFreeJewels(board)
        events.boardShuffled = true
        steps += BoardStep.Shuffle(BoardStep.ShuffleReason.BOOSTER, shuffled)
        return Resolution(steps, events, shuffled)
    }
}

/** Builds the initial board for a level and guarantees it starts with a valid move. */
object BoardFactory {

    fun create(level: LevelConfig, generator: JewelGenerator, idGen: IdGen, rng: Random): Board {
        repeat(30) {
            val board = fill(level, generator, idGen)
            if (MoveFinder.findChain(board) != null) return board
        }
        return fill(level, generator, idGen)
    }

    private fun fill(level: LevelConfig, generator: JewelGenerator, idGen: IdGen): Board {
        val cells = MutableList(Board.COLS * Board.ROWS) { Cell() }
        val board = { Board(cells = cells.toList()) }

        for (row in 0 until Board.ROWS) for (col in 0 until Board.COLS) {
            val code = level.layout[row][col]
            val pos = Position(col, row)
            val index = row * Board.COLS + col

            val tileHp = when (code) {
                'C' -> 1
                'D' -> 2
                else -> 0
            }

            val cell = when (code) {
                'E' -> Cell(piece = PieceInstance(idGen.next(), Piece.Envelope), tileHp = tileHp)
                'T' -> Cell(piece = PieceInstance(idGen.next(), Piece.Chest), tileHp = tileHp)
                else -> {
                    // Avoid seeding orthogonal clusters of 4+ so fresh boards
                    // never open with an instant cascade.
                    val avoid = mutableSetOf<JewelColor>()
                    for (candidate in level.colors) {
                        if (clusterSizeWith(board(), pos, candidate) >= 4) avoid += candidate
                    }
                    val color = generator.nextColorAvoiding(avoid)
                    val lock = when (code) {
                        'N' -> com.lilyxgame.c.game.model.LockType.CHAIN
                        'L' -> com.lilyxgame.c.game.model.LockType.PADLOCK
                        else -> null
                    }
                    Cell(
                        piece = PieceInstance(idGen.next(), Piece.Jewel(color)),
                        lock = lock,
                        lockHp = lock?.maxHp ?: 0,
                        tileHp = tileHp
                    )
                }
            }
            cells[index] = cell
        }
        return Board(cells = cells.toList())
    }

    /** Size of the orthogonal same-color cluster [pos] would join if given [color]. */
    private fun clusterSizeWith(board: Board, pos: Position, color: JewelColor): Int {
        val visited = mutableSetOf(pos)
        val stack = ArrayDeque<Position>()
        for (n in board.neighbors4(pos)) stack += n
        var size = 1
        while (stack.isNotEmpty()) {
            val p = stack.removeLast()
            if (p in visited) continue
            visited += p
            if (board.colorAt(p) == color) {
                size++
                for (n in board.neighbors4(p)) if (n !in visited) stack += n
            }
        }
        return size
    }
}
