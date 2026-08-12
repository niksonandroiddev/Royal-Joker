package com.lilyxgame.c.game.engine

import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.Piece
import com.lilyxgame.c.game.model.Position
import com.lilyxgame.c.game.model.SpecialType

/**
 * Resolves special-piece detonations, adjacent-special combos and chain reactions.
 * Fully deterministic: ties are broken by enum/board order so tests are stable.
 */
object SpecialEngine {

    data class Detonation(
        /** Every cell struck by a blast, including the specials themselves. */
        val hits: Set<Position>,
        /** Specials consumed in this detonation (initial, partner and chain-triggered). */
        val consumed: Map<Position, SpecialType>,
        /** Human-readable combo name when two specials fused, else null. */
        val comboName: String?,
        /** Detonation origin points, for shockwave/shake visuals. */
        val epicenters: Set<Position>
    ) {
        val isCombo: Boolean get() = comboName != null
    }

    /** Priority when choosing a fusion partner among neighbors. */
    private val partnerPriority = listOf(
        SpecialType.RAINBOW_PRISM,
        SpecialType.CROWN_CLEAR,
        SpecialType.CARD_BOMB,
        SpecialType.JOKER_WILD
    )

    fun specialAt(board: Board, pos: Position): SpecialType? =
        (board[pos].piece?.piece as? Piece.Special)?.type

    /**
     * Detonate the special at [pos]. If another special sits in one of its eight
     * neighboring cells, the two fuse into a combo with a bigger effect.
     * Any further special caught in a blast detonates too (chain reaction).
     */
    fun detonate(board: Board, pos: Position): Detonation? {
        val initial = specialAt(board, pos) ?: return null
        val consumed = linkedMapOf<Position, SpecialType>()
        val hits = mutableSetOf<Position>()
        val epicenters = mutableSetOf<Position>()
        val queue = ArrayDeque<Position>()

        val partnerPos = board.neighbors8(pos)
            .filter { specialAt(board, it) != null && !board[it].isLocked }
            .minByOrNull { partnerPriority.indexOf(specialAt(board, it)!!) }

        var comboName: String? = null
        if (partnerPos != null) {
            val partner = specialAt(board, partnerPos)!!
            consumed[pos] = initial
            consumed[partnerPos] = partner
            epicenters += pos
            epicenters += partnerPos
            hits += pos
            hits += partnerPos
            val (name, targets) = comboEffect(board, initial, pos, partner, partnerPos)
            comboName = name
            hits += targets
        } else {
            queue += pos
        }

        // Chain reaction: any special caught by a blast detonates with its single effect.
        var guard = 0
        while (true) {
            // Enqueue newly struck specials.
            for (h in hits.toList()) {
                if (h !in consumed && specialAt(board, h) != null && !board[h].isLocked && h !in queue) {
                    queue += h
                }
            }
            val next = queue.removeFirstOrNull() ?: break
            if (next in consumed) continue
            val type = specialAt(board, next) ?: continue
            consumed[next] = type
            epicenters += next
            hits += next
            hits += singleEffect(board, type, next)
            if (++guard > 64) break
        }

        return Detonation(hits, consumed, comboName, epicenters)
    }

    /** The cells struck by one special detonating alone. */
    fun singleEffect(board: Board, type: SpecialType, pos: Position): Set<Position> = when (type) {
        SpecialType.CARD_BOMB -> square(board, pos, 1)
        SpecialType.CROWN_CLEAR -> rowAndColumn(board, pos, 0)
        SpecialType.JOKER_WILD -> jokerMimic(board, pos)
        SpecialType.RAINBOW_PRISM -> allOfColors(board, topColors(board, 1))
    }

    private fun comboEffect(
        board: Board,
        a: SpecialType,
        aPos: Position,
        b: SpecialType,
        bPos: Position
    ): Pair<String, Set<Position>> {
        val pair = setOf(a, b)
        fun has(t: SpecialType) = t in pair
        return when {
            a == SpecialType.CARD_BOMB && b == SpecialType.CARD_BOMB ->
                "TWIN CARD BOMBS" to square(board, aPos, 2)

            a == SpecialType.CROWN_CLEAR && b == SpecialType.CROWN_CLEAR ->
                "TWIN CROWNS" to (rowAndColumn(board, aPos, 0) + rowAndColumn(board, bPos, 0))

            a == SpecialType.RAINBOW_PRISM && b == SpecialType.RAINBOW_PRISM ->
                "GRAND MASQUERADE" to board.positions().toSet()

            has(SpecialType.CROWN_CLEAR) && has(SpecialType.CARD_BOMB) ->
                "CROWNED EXPLOSION" to rowAndColumn(board, if (a == SpecialType.CROWN_CLEAR) aPos else bPos, 1)

            has(SpecialType.RAINBOW_PRISM) && has(SpecialType.CROWN_CLEAR) ->
                "PRISMATIC CORONATION" to (allOfColors(board, topColors(board, 1)) +
                    rowAndColumn(board, aPos, 0) + rowAndColumn(board, bPos, 0))

            has(SpecialType.RAINBOW_PRISM) && has(SpecialType.CARD_BOMB) ->
                "PRISM DETONATION" to (allOfColors(board, topColors(board, 1)) + square(board, aPos, 2))

            // Joker fusions: the joker doubles its partner's power.
            has(SpecialType.JOKER_WILD) && has(SpecialType.CARD_BOMB) ->
                "JOKER'S BOMB" to square(board, aPos, 2)

            has(SpecialType.JOKER_WILD) && has(SpecialType.CROWN_CLEAR) ->
                "JOKER'S CROWN" to rowAndColumn(board, if (a == SpecialType.CROWN_CLEAR) aPos else bPos, 1)

            has(SpecialType.JOKER_WILD) && has(SpecialType.RAINBOW_PRISM) ->
                "JOKER'S PRISM" to allOfColors(board, topColors(board, 2))

            else -> "JOKER'S TRICK" to (jokerMimic(board, aPos) + jokerMimic(board, bPos))
        }
    }

    /** A (2r+1)x(2r+1) square clamped to the board. */
    fun square(board: Board, center: Position, radius: Int): Set<Position> = buildSet {
        for (dr in -radius..radius) for (dc in -radius..radius) {
            val p = Position(center.col + dc, center.row + dr)
            if (board.contains(p)) add(p)
        }
    }

    /** Full row(s) and column(s) around [pos], [extra] extra lines on each side. */
    fun rowAndColumn(board: Board, pos: Position, extra: Int): Set<Position> = buildSet {
        for (d in -extra..extra) {
            val row = pos.row + d
            if (row in 0 until board.rows) for (c in 0 until board.cols) add(Position(c, row))
            val col = pos.col + d
            if (col in 0 until board.cols) for (r in 0 until board.rows) add(Position(col, r))
        }
    }

    /** A tapped joker mimics the most common color among its neighbors and clears that color. */
    private fun jokerMimic(board: Board, pos: Position): Set<Position> {
        val counts = mutableMapOf<JewelColor, Int>()
        for (n in board.neighbors8(pos)) {
            board.colorAt(n)?.let { counts[it] = (counts[it] ?: 0) + 1 }
        }
        val color = counts.entries
            .sortedWith(compareByDescending<Map.Entry<JewelColor, Int>> { it.value }.thenBy { it.key.ordinal })
            .firstOrNull()?.key
            ?: return board.neighbors8(pos).toSet()
        return allOfColors(board, listOf(color))
    }

    /** The [n] most numerous jewel colors on the board (deterministic tie-break). */
    fun topColors(board: Board, n: Int): List<JewelColor> {
        val counts = mutableMapOf<JewelColor, Int>()
        board.forEach { _, cell ->
            (cell.piece?.piece as? Piece.Jewel)?.let { counts[it.color] = (counts[it.color] ?: 0) + 1 }
        }
        return counts.entries
            .sortedWith(compareByDescending<Map.Entry<JewelColor, Int>> { it.value }.thenBy { it.key.ordinal })
            .take(n)
            .map { it.key }
    }

    fun allOfColors(board: Board, colors: List<JewelColor>): Set<Position> = buildSet {
        board.forEach { pos, cell ->
            val jewel = cell.piece?.piece as? Piece.Jewel ?: return@forEach
            if (jewel.color in colors && !cell.isLocked) add(pos)
        }
    }
}
