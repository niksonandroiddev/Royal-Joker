package com.lilyxgame.c.game.model






enum class JewelColor(
    val displayName: String,
    val shortName: String,
    val rarity: JewelRarity,
    val spawnWeight: Int
) {
    RUBY("Ruby of the Red Mask", "Ruby", JewelRarity.COMMON, 10),
    SAPPHIRE("Midnight Sapphire", "Sapphire", JewelRarity.COMMON, 10),
    TOPAZ("Gilded Topaz", "Topaz", JewelRarity.COMMON, 10),
    EMERALD("Verdant Emerald", "Emerald", JewelRarity.RARE, 9),
    AMETHYST("Royal Amethyst", "Amethyst", JewelRarity.RARE, 9),
    CYAN_DIAMOND("Harlequin Diamond", "Diamond", JewelRarity.EPIC, 8),
    PINK_HEART("Heart of the Ball", "Heart", JewelRarity.EPIC, 8),
    MOONSTONE("Phantom Moonstone", "Moonstone", JewelRarity.LEGENDARY, 7)
}

enum class JewelRarity(val displayName: String) {
    COMMON("Common"),
    RARE("Rare"),
    EPIC("Epic"),
    LEGENDARY("Legendary")
}

enum class SpecialType(val displayName: String) {
    CARD_BOMB("Card Bomb"),
    CROWN_CLEAR("Royal Crown"),
    JOKER_WILD("Joker Wild"),
    RAINBOW_PRISM("Rainbow Prism")
}


sealed interface Piece {
    data class Jewel(val color: JewelColor) : Piece
    data class Special(val type: SpecialType, val origin: JewelColor?) : Piece


    data object Chest : Piece


    data object Envelope : Piece
}


data class PieceInstance(val id: Long, val piece: Piece)

enum class LockType(val maxHp: Int) {

    CHAIN(1),


    PADLOCK(2)
}

data class Position(val col: Int, val row: Int) {
    fun isAdjacent(other: Position): Boolean {
        if (this == other) return false
        return kotlin.math.abs(col - other.col) <= 1 && kotlin.math.abs(row - other.row) <= 1
    }
}

data class Cell(
    val piece: PieceInstance? = null,
    val lock: LockType? = null,
    val lockHp: Int = 0,

    val tileHp: Int = 0
) {
    val isLocked: Boolean get() = lock != null && lockHp > 0
}
