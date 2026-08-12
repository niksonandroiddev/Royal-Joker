package com.lilyxgame.c.game.model

/**
 * Immutable 7x8 board. Row 0 is the top row; gravity pulls toward row (rows - 1).
 */
data class Board(
    val cols: Int = COLS,
    val rows: Int = ROWS,
    val cells: List<Cell>
) {
    init {
        require(cells.size == cols * rows) { "Board needs ${cols * rows} cells, got ${cells.size}" }
    }

    fun index(pos: Position): Int = pos.row * cols + pos.col

    fun contains(pos: Position): Boolean =
        pos.col in 0 until cols && pos.row in 0 until rows

    operator fun get(pos: Position): Cell = cells[index(pos)]

    operator fun get(col: Int, row: Int): Cell = cells[row * cols + col]

    fun with(pos: Position, cell: Cell): Board {
        val next = cells.toMutableList()
        next[index(pos)] = cell
        return copy(cells = next)
    }

    fun withAll(changes: Map<Position, Cell>): Board {
        if (changes.isEmpty()) return this
        val next = cells.toMutableList()
        for ((pos, cell) in changes) next[index(pos)] = cell
        return copy(cells = next)
    }

    inline fun forEach(action: (Position, Cell) -> Unit) {
        for (row in 0 until rows) for (col in 0 until cols) {
            action(Position(col, row), this[col, row])
        }
    }

    fun positions(): List<Position> =
        (0 until rows).flatMap { row -> (0 until cols).map { col -> Position(col, row) } }

    fun neighbors8(pos: Position): List<Position> = buildList {
        for (dr in -1..1) for (dc in -1..1) {
            if (dr == 0 && dc == 0) continue
            val p = Position(pos.col + dc, pos.row + dr)
            if (this@Board.contains(p)) add(p)
        }
    }

    fun neighbors4(pos: Position): List<Position> = buildList {
        for ((dc, dr) in listOf(0 to -1, 0 to 1, -1 to 0, 1 to 0)) {
            val p = Position(pos.col + dc, pos.row + dr)
            if (this@Board.contains(p)) add(p)
        }
    }

    /** A jewel the player may include in a chain: colored or wild, and not locked. */
    fun isSelectable(pos: Position): Boolean {
        val cell = this[pos]
        if (cell.isLocked) return false
        return when (val piece = cell.piece?.piece) {
            is Piece.Jewel -> true
            is Piece.Special -> piece.type == SpecialType.JOKER_WILD
            else -> false
        }
    }

    fun colorAt(pos: Position): JewelColor? =
        (this[pos].piece?.piece as? Piece.Jewel)?.color

    fun isWild(pos: Position): Boolean =
        (this[pos].piece?.piece as? Piece.Special)?.type == SpecialType.JOKER_WILD

    fun countTiles(): Int = cells.sumOf { it.tileHp.coerceAtMost(1) }

    fun countLocks(type: LockType): Int = cells.count { it.lock == type && it.lockHp > 0 }

    fun countPieces(predicate: (Piece) -> Boolean): Int =
        cells.count { cell -> cell.piece?.piece?.let(predicate) == true }

    companion object {
        const val COLS = 7
        const val ROWS = 8
    }
}
