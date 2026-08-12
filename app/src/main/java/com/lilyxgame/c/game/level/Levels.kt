package com.lilyxgame.c.game.level

import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.JewelColor.AMETHYST
import com.lilyxgame.c.game.model.JewelColor.CYAN_DIAMOND
import com.lilyxgame.c.game.model.JewelColor.EMERALD
import com.lilyxgame.c.game.model.JewelColor.MOONSTONE
import com.lilyxgame.c.game.model.JewelColor.PINK_HEART
import com.lilyxgame.c.game.model.JewelColor.RUBY
import com.lilyxgame.c.game.model.JewelColor.SAPPHIRE
import com.lilyxgame.c.game.model.JewelColor.TOPAZ
import com.lilyxgame.c.game.model.SpecialType

/**
 * The 40 handcrafted heists of the masquerade vault.
 *
 * Chapter 1 (1-10): chains, color collection, cracked tiles.
 * Chapter 2 (11-20): golden chains, padlocks, then royal chests.
 * Chapter 3 (21-30): sealed envelopes and combined objectives.
 * Chapter 4 (31-40): special-piece mastery and Showtime finales.
 */
object Levels {

    private val OPEN = listOf(
        ".......", ".......", ".......", ".......",
        ".......", ".......", ".......", "......."
    )

    private fun level(
        id: Int,
        name: String,
        moves: Int,
        colors: List<JewelColor>,
        objectives: List<Objective>,
        stars: Triple<Int, Int, Int>,
        layout: List<String> = OPEN
    ) = LevelConfig(id, name, moves, colors, objectives, layout, stars)

    private val c4 = listOf(RUBY, SAPPHIRE, TOPAZ, EMERALD)
    private val c5 = listOf(RUBY, SAPPHIRE, TOPAZ, EMERALD, AMETHYST)
    private val c5d = listOf(RUBY, SAPPHIRE, TOPAZ, EMERALD, CYAN_DIAMOND)
    private val c5h = listOf(RUBY, SAPPHIRE, TOPAZ, AMETHYST, PINK_HEART)
    private val c6 = listOf(RUBY, SAPPHIRE, TOPAZ, EMERALD, AMETHYST, CYAN_DIAMOND)
    private val c6h = listOf(RUBY, SAPPHIRE, TOPAZ, EMERALD, AMETHYST, PINK_HEART)
    private val c6m = listOf(RUBY, SAPPHIRE, TOPAZ, EMERALD, AMETHYST, MOONSTONE)
    private val c7 = listOf(RUBY, SAPPHIRE, TOPAZ, EMERALD, AMETHYST, CYAN_DIAMOND, PINK_HEART)
    private val c7m = listOf(RUBY, SAPPHIRE, TOPAZ, EMERALD, AMETHYST, CYAN_DIAMOND, MOONSTONE)

    val all: List<LevelConfig> = listOf(

        // ------------------------------------------------ Chapter 1: The Velvet Foyer
        level(
            1, "First Steps of the Ball", 20, c4,
            listOf(Objective.CollectJewels(RUBY, 20)),
            Triple(900, 1500, 2400)
        ),
        level(
            2, "Sapphire Waltz", 20, c4,
            listOf(Objective.CollectJewels(SAPPHIRE, 25), Objective.CollectJewels(TOPAZ, 25)),
            Triple(1100, 1900, 3000)
        ),
        level(
            3, "The Long Chain", 18, c4,
            listOf(Objective.ReachScore(2000)),
            Triple(2000, 3000, 4500)
        ),
        level(
            4, "Emerald Invitation", 20, c5,
            listOf(Objective.CollectJewels(EMERALD, 30), Objective.CollectJewels(AMETHYST, 20)),
            Triple(1400, 2300, 3600)
        ),
        level(
            5, "Masked Rehearsal", 22, c5,
            listOf(Objective.CollectJewels(RUBY, 30), Objective.ReachScore(2600)),
            Triple(2600, 3800, 5500)
        ),
        level(
            6, "Cracked Marble", 20, c5,
            listOf(Objective.ClearTiles(12)),
            Triple(1600, 2600, 4000),
            listOf(
                ".......",
                ".......",
                "..CCC..",
                ".CCCCC.",
                ".CCCC..",
                "..CC...",
                ".......",
                "......."
            )
        ),
        level(
            7, "The Fractured Floor", 22, c5,
            listOf(Objective.ClearTiles(16), Objective.CollectJewels(SAPPHIRE, 25)),
            Triple(1900, 3000, 4600),
            listOf(
                ".......",
                ".CC.CC.",
                ".CC.CC.",
                ".......",
                ".CC.CC.",
                ".CC.CC.",
                ".......",
                "......."
            )
        ),
        level(
            8, "Deep Fissures", 22, c5,
            listOf(Objective.ClearTiles(10)),
            Triple(2000, 3200, 4800),
            listOf(
                ".......",
                ".......",
                "..DDD..",
                ".DCDCD.",
                "..DDD..",
                "...D...",
                ".......",
                "......."
            )
        ),
        level(
            9, "Five in a Row", 20, c5,
            listOf(Objective.CreateSpecials(null, 3), Objective.ReachScore(3000)),
            Triple(3000, 4200, 6000)
        ),
        level(
            10, "Foyer Finale", 24, c5,
            listOf(
                Objective.ClearTiles(18),
                Objective.CollectJewels(RUBY, 35),
                Objective.CollectJewels(EMERALD, 30)
            ),
            Triple(2600, 4000, 6200),
            listOf(
                "CC...CC",
                "C.....C",
                "..CCC..",
                ".CCDCC.",
                "..CCC..",
                "C.....C",
                "CC...CC",
                "......."
            )
        ),

        // ------------------------------------------------ Chapter 2: Hall of Mirrors
        level(
            11, "Chained Reflections", 20, c5,
            listOf(Objective.BreakChains(5)),
            Triple(1800, 2900, 4400),
            listOf(
                ".......",
                ".......",
                ".N...N.",
                "..N.N..",
                "...N...",
                ".......",
                ".......",
                "......."
            )
        ),
        level(
            12, "Diamond Debut", 22, c5d,
            listOf(Objective.BreakChains(8), Objective.CollectJewels(CYAN_DIAMOND, 25)),
            Triple(2200, 3400, 5200),
            listOf(
                ".......",
                ".NN.NN.",
                ".......",
                "..N.N..",
                "..N.N..",
                ".......",
                ".......",
                "......."
            )
        ),
        level(
            13, "The Locked Gallery", 22, c5d,
            listOf(Objective.OpenLocks(5)),
            Triple(2000, 3200, 5000),
            listOf(
                ".......",
                ".......",
                ".L...L.",
                ".......",
                "...L...",
                ".......",
                ".L...L.",
                "......."
            )
        ),
        level(
            14, "Guards and Chains", 24, c5d,
            listOf(Objective.OpenLocks(4), Objective.BreakChains(4)),
            Triple(2400, 3800, 5800),
            listOf(
                ".......",
                "..L.L..",
                ".N...N.",
                ".......",
                ".N...N.",
                "..L.L..",
                ".......",
                "......."
            )
        ),
        level(
            15, "Mirror Maze", 24, c6,
            listOf(Objective.OpenLocks(5), Objective.ClearTiles(8)),
            Triple(2800, 4400, 6600),
            listOf(
                "L.....L",
                ".C...C.",
                "..C.C..",
                "...L...",
                "..C.C..",
                ".C...C.",
                "L.....L",
                "......."
            )
        ),
        level(
            16, "The First Chest", 22, c5d,
            listOf(Objective.DeliverChests(1)),
            Triple(1900, 3000, 4600),
            listOf(
                "...T...",
                ".......",
                ".......",
                ".......",
                ".......",
                ".......",
                ".......",
                "......."
            )
        ),
        level(
            17, "Twin Treasures", 24, c5d,
            listOf(Objective.DeliverChests(2), Objective.CollectJewels(RUBY, 30)),
            Triple(2400, 3800, 5800),
            listOf(
                ".T...T.",
                ".......",
                ".......",
                ".......",
                ".......",
                ".......",
                ".......",
                "......."
            )
        ),
        level(
            18, "Heart of the Heist", 24, c5h,
            listOf(Objective.DeliverChests(2), Objective.CollectJewels(PINK_HEART, 25)),
            Triple(2600, 4000, 6000),
            listOf(
                "..T.T..",
                ".......",
                ".......",
                "..C.C..",
                "..C.C..",
                ".......",
                ".......",
                "......."
            )
        ),
        level(
            19, "Chest Under Guard", 26, c6,
            listOf(Objective.DeliverChests(2), Objective.OpenLocks(4)),
            Triple(3000, 4600, 7000),
            listOf(
                ".T...T.",
                ".......",
                ".L...L.",
                ".......",
                ".L...L.",
                ".......",
                ".......",
                "......."
            )
        ),
        level(
            20, "Hall of Mirrors Finale", 26, c6,
            listOf(
                Objective.DeliverChests(3),
                Objective.ClearTiles(10),
                Objective.ReachScore(5000)
            ),
            Triple(5000, 7000, 9500),
            listOf(
                ".T.T.T.",
                ".......",
                "..CCC..",
                ".CC.CC.",
                "..CCC..",
                ".......",
                ".......",
                "......."
            )
        ),

        // ------------------------------------------------ Chapter 3: The Gilded Stair
        level(
            21, "Sealed Correspondence", 22, c6,
            listOf(Objective.OpenEnvelopes(4)),
            Triple(2200, 3400, 5200),
            listOf(
                ".......",
                "..E.E..",
                ".......",
                "..E.E..",
                ".......",
                ".......",
                ".......",
                "......."
            )
        ),
        level(
            22, "Letters and Locks", 24, c6,
            listOf(Objective.OpenEnvelopes(4), Objective.OpenLocks(4)),
            Triple(2600, 4000, 6200),
            listOf(
                ".......",
                ".E...E.",
                "..L.L..",
                ".......",
                "..L.L..",
                ".E...E.",
                ".......",
                "......."
            )
        ),
        level(
            23, "The Bomb Courier", 22, c6,
            listOf(Objective.CreateSpecials(SpecialType.CARD_BOMB, 3), Objective.ReachScore(4200)),
            Triple(4200, 6000, 8500)
        ),
        level(
            24, "Gilded Post", 26, c6h,
            listOf(
                Objective.OpenEnvelopes(4),
                Objective.CollectJewels(PINK_HEART, 30),
                Objective.ClearTiles(8)
            ),
            Triple(3000, 4600, 7000),
            listOf(
                "..E.E..",
                ".......",
                ".C...C.",
                "..CEC..",
                ".C...C.",
                ".......",
                "..E....",
                "......."
            )
        ),
        level(
            25, "Stairway Cascade", 24, c5,
            listOf(Objective.ReachScore(6000), Objective.CollectJewels(AMETHYST, 40)),
            Triple(6000, 8200, 11000),
            listOf(
                "C......",
                "CC.....",
                "CCC....",
                "CCCC...",
                "CCCCC..",
                "CCCCCC.",
                "CCCCCCC",
                "......."
            )
        ),
        level(
            26, "Phantom's Entrance", 24, c6m,
            listOf(Objective.CollectJewels(MOONSTONE, 20), Objective.CreateSpecials(null, 4)),
            Triple(3600, 5400, 8000)
        ),
        level(
            27, "The Crowded Vault", 28, c6,
            listOf(
                Objective.DeliverChests(2),
                Objective.OpenEnvelopes(3),
                Objective.BreakChains(5)
            ),
            Triple(3400, 5200, 7800),
            listOf(
                ".T.E.T.",
                ".......",
                ".N.N.N.",
                ".......",
                "..N.N..",
                ".E...E.",
                ".......",
                "......."
            )
        ),
        level(
            28, "Crown Jewels", 24, c6,
            listOf(Objective.CreateSpecials(SpecialType.CROWN_CLEAR, 2), Objective.ReachScore(5200)),
            Triple(5200, 7400, 10000)
        ),
        level(
            29, "The Deep Cellar", 28, c6m,
            listOf(Objective.ClearTiles(24), Objective.OpenLocks(4)),
            Triple(3800, 5800, 8600),
            listOf(
                ".......",
                ".......",
                "DDDDDDD",
                "CCCCCCC",
                "L.....L",
                "CCCCCCC",
                "DD...DD",
                ".L...L."
            )
        ),
        level(
            30, "Gilded Stair Finale", 30, c7,
            listOf(
                Objective.DeliverChests(2),
                Objective.OpenEnvelopes(4),
                Objective.ClearTiles(14),
                Objective.ReachScore(7000)
            ),
            Triple(7000, 9500, 13000),
            listOf(
                ".T...T.",
                "..E.E..",
                ".CCCCC.",
                ".C...C.",
                ".C...C.",
                ".CCCCC.",
                "..E.E..",
                "......."
            )
        ),

        // ------------------------------------------------ Chapter 4: Joker's Inner Vault
        level(
            31, "Showtime Rehearsal", 24, c6,
            listOf(Objective.ActivateShowtime(1), Objective.ReachScore(5000)),
            Triple(5000, 7200, 10000)
        ),
        level(
            32, "The Wild Card", 26, c6h,
            listOf(Objective.CreateSpecials(SpecialType.JOKER_WILD, 1), Objective.CollectJewels(RUBY, 45)),
            Triple(4400, 6600, 9500)
        ),
        level(
            33, "Prism Architect", 26, c6,
            listOf(Objective.CreateSpecials(SpecialType.RAINBOW_PRISM, 1), Objective.ReachScore(5600)),
            Triple(5600, 8000, 11500)
        ),
        level(
            34, "The Iron Masquerade", 30, c6m,
            listOf(Objective.OpenLocks(6), Objective.BreakChains(6), Objective.ClearTiles(4)),
            Triple(4400, 6800, 10000),
            listOf(
                "L.N.N.L",
                ".......",
                ".C...C.",
                "N..L..N",
                ".C...C.",
                "N.....N",
                ".......",
                "L..L..L"
            )
        ),
        level(
            35, "Triple Convoy", 30, c6,
            listOf(Objective.DeliverChests(4), Objective.ReachScore(6400)),
            Triple(6400, 9000, 12500),
            listOf(
                "T.T.T.T",
                ".......",
                ".......",
                "..N.N..",
                ".......",
                ".L...L.",
                ".......",
                "......."
            )
        ),
        level(
            36, "Double Showtime", 28, c6h,
            listOf(Objective.ActivateShowtime(2), Objective.CollectJewels(PINK_HEART, 35)),
            Triple(5400, 7800, 11000)
        ),
        level(
            37, "The Combo Parlor", 28, c6,
            listOf(Objective.CreateSpecials(null, 6), Objective.ReachScore(7500)),
            Triple(7500, 10500, 14500)
        ),
        level(
            38, "Vault of Echoes", 32, c7m,
            listOf(
                Objective.OpenEnvelopes(6),
                Objective.CollectJewels(MOONSTONE, 25),
                Objective.ClearTiles(12)
            ),
            Triple(5600, 8200, 12000),
            listOf(
                "E..C..E",
                ".CCDCC.",
                ".......",
                "E.CCC.E",
                "..CDC..",
                ".......",
                "E.....E",
                ".......",
            )
        ),
        level(
            39, "The Final Rehearsal", 32, c7,
            listOf(
                Objective.ActivateShowtime(1),
                Objective.CreateSpecials(null, 5),
                Objective.DeliverChests(2)
            ),
            Triple(6800, 9800, 14000),
            listOf(
                ".T...T.",
                ".......",
                "..CCC..",
                ".NCDCN.",
                "..CCC..",
                ".......",
                ".L...L.",
                "......."
            )
        ),
        level(
            40, "The Grand Masquerade Heist", 34, c7,
            listOf(
                Objective.DeliverChests(3),
                Objective.OpenLocks(4),
                Objective.OpenEnvelopes(4),
                Objective.ReachScore(10000)
            ),
            Triple(10000, 14000, 19000),
            listOf(
                "T..E..T",
                ".L...L.",
                "..CCC..",
                "E.CTC.E",
                "..CCC..",
                ".L...L.",
                ".N...N.",
                "..E....",
            )
        )
    )

    fun byId(id: Int): LevelConfig = all.first { it.id == id }

    const val COUNT = 40

    /** Total stars obtainable in a chapter. */
    const val STARS_PER_CHAPTER = Chapters.LEVELS_PER_CHAPTER * 3
}
