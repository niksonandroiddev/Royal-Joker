package com.lilyxgame.c

import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.Cell
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.LockType
import com.lilyxgame.c.game.model.Piece
import com.lilyxgame.c.game.model.PieceInstance
import com.lilyxgame.c.game.model.Position
import com.lilyxgame.c.game.model.SpecialType

/**
 * Builds test boards from 8 strings of 7 chars:
 *   r/s/t/e/a/c/h/m = ruby/sapphire/topaz/emerald/amethyst/cyan/heart/moonstone
 *   B/C/W/P = bomb/crown/wild/prism specials
 *   X = chest, V = envelope, '.' = empty
 * Uppercase jewel letters (R/S/T/E/A) get a chain lock; digits 1/2 add a padlock
 * to the cell of the previous... (kept simple: use helpers below instead).
 */
object TestBoards {

    private var nextId = 1000L

    fun id(): Long = nextId++

    fun jewel(color: JewelColor) = PieceInstance(id(), Piece.Jewel(color))

    fun special(type: SpecialType, origin: JewelColor? = null) =
        PieceInstance(id(), Piece.Special(type, origin))

    fun colorFor(char: Char): JewelColor? = when (char.lowercaseChar()) {
        'r' -> JewelColor.RUBY
        's' -> JewelColor.SAPPHIRE
        't' -> JewelColor.TOPAZ
        'e' -> JewelColor.EMERALD
        'a' -> JewelColor.AMETHYST
        'c' -> JewelColor.CYAN_DIAMOND
        'h' -> JewelColor.PINK_HEART
        'm' -> JewelColor.MOONSTONE
        else -> null
    }

    fun build(rows: List<String>): Board {
        require(rows.size == Board.ROWS && rows.all { it.length == Board.COLS })
        val cells = rows.flatMap { row ->
            row.map { char ->
                when (char) {
                    '.' -> Cell()
                    'B' -> Cell(piece = special(SpecialType.CARD_BOMB, JewelColor.RUBY))
                    'C' -> Cell(piece = special(SpecialType.CROWN_CLEAR, JewelColor.RUBY))
                    'W' -> Cell(piece = special(SpecialType.JOKER_WILD, null))
                    'P' -> Cell(piece = special(SpecialType.RAINBOW_PRISM, null))
                    'X' -> Cell(piece = PieceInstance(id(), Piece.Chest))
                    'V' -> Cell(piece = PieceInstance(id(), Piece.Envelope))
                    else -> {
                        val color = colorFor(char)
                        if (color != null) {
                            val locked = char.isUpperCase()
                            Cell(
                                piece = jewel(color),
                                lock = if (locked) LockType.CHAIN else null,
                                lockHp = if (locked) 1 else 0
                            )
                        } else {
                            Cell()
                        }
                    }
                }
            }
        }
        return Board(cells = cells)
    }

    fun Board.withLock(pos: Position, lock: LockType): Board =
        with(pos, this[pos].copy(lock = lock, lockHp = lock.maxHp))

    fun Board.withTile(pos: Position, hp: Int): Board =
        with(pos, this[pos].copy(tileHp = hp))

    fun p(col: Int, row: Int) = Position(col, row)

    /**
     * A board with no possible chain: a 2x2 block pattern of four colors is a
     * proper coloring of the king graph, so no two adjacent cells (including
     * diagonals) ever share a color.
     */
    fun noMovesBoard(): Board {
        val palette = "rste"
        val rows = (0 until Board.ROWS).map { row ->
            buildString {
                for (col in 0 until Board.COLS) {
                    append(palette[(row % 2) * 2 + (col % 2)])
                }
            }
        }
        return build(rows)
    }
}
