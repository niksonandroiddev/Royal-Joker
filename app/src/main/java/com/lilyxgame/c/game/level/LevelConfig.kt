package com.lilyxgame.c.game.level

import com.lilyxgame.c.game.model.JewelColor

/**
 * A handcrafted level. The [layout] is 8 strings of 7 characters (row 0 = top):
 *
 *  '.' empty floor        'C' cracked tile (1 hp)   'D' deep cracked tile (2 hp)
 *  'N' chained jewel      'L' padlocked jewel       'E' sealed envelope
 *  'T' royal chest
 */
data class LevelConfig(
    val id: Int,
    val name: String,
    val moves: Int,
    val colors: List<JewelColor>,
    val objectives: List<Objective>,
    val layout: List<String>,
    /** Score needed for 1, 2 and 3 stars. Star 1 also requires completing all objectives. */
    val starScores: Triple<Int, Int, Int>
) {
    init {
        require(layout.size == 8 && layout.all { it.length == 7 }) {
            "Level $id layout must be 8 rows x 7 cols"
        }
    }

    val chapterIndex: Int get() = (id - 1) / Chapters.LEVELS_PER_CHAPTER
}

data class Chapter(
    val index: Int,
    val name: String,
    val tagline: String,
    /** Total stars (across all levels) required to enter this chapter. */
    val starsRequired: Int
)

object Chapters {
    const val LEVELS_PER_CHAPTER = 10

    val all = listOf(
        Chapter(0, "The Velvet Foyer", "Slip past the doormen of the masquerade.", 0),
        Chapter(1, "Hall of Mirrors", "Every reflection hides a jewel.", 12),
        Chapter(2, "The Gilded Stair", "Climb toward the royal vaults.", 30),
        Chapter(3, "Joker's Inner Vault", "The grand prize of the heist.", 52)
    )

    fun forLevel(levelId: Int): Chapter = all[(levelId - 1) / LEVELS_PER_CHAPTER]
}
