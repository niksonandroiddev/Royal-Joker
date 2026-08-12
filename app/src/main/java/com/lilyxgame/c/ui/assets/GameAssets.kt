package com.lilyxgame.c.ui.assets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.lilyxgame.c.R
import com.lilyxgame.c.domain.BoosterType
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.SpecialType
import com.lilyxgame.c.ui.theme.JewelAccents

/**
 * Central mapping from game entities to the supplied art, plus per-sprite crop
 * rectangles that trim empty margins (and a few stray pixels) so every gem
 * renders centered in its cell. The source PNGs themselves are never modified.
 */
@Immutable
data class Sprite(
    val bitmap: ImageBitmap,
    val srcOffset: IntOffset,
    val srcSize: IntSize
) {
    val aspect: Float get() = srcSize.width.toFloat() / srcSize.height
}

@Immutable
class GameSprites(
    private val jewels: Map<JewelColor, Sprite>,
    private val specials: Map<SpecialType, Sprite>,
    val crackedTile: ImageBitmap,
    val chainLock: ImageBitmap,
    val padlock: ImageBitmap,
    val envelope: ImageBitmap,
    val chestClosed: ImageBitmap,
    val chestOpen: ImageBitmap
) {
    fun jewel(color: JewelColor): Sprite = jewels.getValue(color)
    fun special(type: SpecialType): Sprite = specials.getValue(type)
}

/** Load every board sprite exactly once per composition tree. */
@Composable
fun rememberGameSprites(): GameSprites {
    val ruby = ImageBitmap.imageResource(R.drawable.jewel_ruby)
    val sapphire = ImageBitmap.imageResource(R.drawable.jewel_sapphire)
    val topaz = ImageBitmap.imageResource(R.drawable.jewel_topaz)
    val emerald = ImageBitmap.imageResource(R.drawable.jewel_emerald)
    val amethyst = ImageBitmap.imageResource(R.drawable.jewel_amethyst)
    val cyan = ImageBitmap.imageResource(R.drawable.jewel_cyan_diamond)
    val heart = ImageBitmap.imageResource(R.drawable.jewel_pink_heart)
    val moonstone = ImageBitmap.imageResource(R.drawable.jewel_moonstone)
    val bomb = ImageBitmap.imageResource(R.drawable.special_card_bomb)
    val crown = ImageBitmap.imageResource(R.drawable.special_crown_clear)
    val joker = ImageBitmap.imageResource(R.drawable.special_joker_wild)
    val prism = ImageBitmap.imageResource(R.drawable.special_rainbow_prism)

    fun crop(bitmap: ImageBitmap, l: Int, t: Int, r: Int, b: Int) =
        Sprite(bitmap, IntOffset(l, t), IntSize(r - l, b - t))

    return GameSprites(
        jewels = mapOf(
            JewelColor.RUBY to crop(ruby, 13, 11, 242, 245),
            JewelColor.SAPPHIRE to crop(sapphire, 14, 11, 242, 244),
            JewelColor.TOPAZ to crop(topaz, 12, 11, 242, 244),
            JewelColor.EMERALD to crop(emerald, 26, 11, 230, 245),
            JewelColor.AMETHYST to crop(amethyst, 14, 12, 240, 244),
            JewelColor.CYAN_DIAMOND to crop(cyan, 32, 9, 224, 199),
            JewelColor.PINK_HEART to crop(heart, 27, 9, 228, 199),
            JewelColor.MOONSTONE to crop(moonstone, 38, 9, 219, 193)
        ),
        specials = mapOf(
            SpecialType.CARD_BOMB to crop(bomb, 9, 25, 247, 226),
            SpecialType.CROWN_CLEAR to crop(crown, 10, 19, 247, 235),
            SpecialType.JOKER_WILD to crop(joker, 10, 20, 246, 236),
            SpecialType.RAINBOW_PRISM to crop(prism, 10, 19, 246, 236)
        ),
        crackedTile = ImageBitmap.imageResource(R.drawable.obstacle_cracked_tile),
        chainLock = ImageBitmap.imageResource(R.drawable.obstacle_chain),
        padlock = ImageBitmap.imageResource(R.drawable.obstacle_padlock),
        envelope = ImageBitmap.imageResource(R.drawable.obstacle_card_envelope),
        chestClosed = ImageBitmap.imageResource(R.drawable.reward_chest_closed),
        chestOpen = ImageBitmap.imageResource(R.drawable.reward_chest_open)
    )
}

/** Accent color used for a jewel's glow, trail and particles. */
val JewelColor.accent: Color
    get() = when (this) {
        JewelColor.RUBY -> JewelAccents.ruby
        JewelColor.SAPPHIRE -> JewelAccents.sapphire
        JewelColor.TOPAZ -> JewelAccents.topaz
        JewelColor.EMERALD -> JewelAccents.emerald
        JewelColor.AMETHYST -> JewelAccents.amethyst
        JewelColor.CYAN_DIAMOND -> JewelAccents.cyan
        JewelColor.PINK_HEART -> JewelAccents.heart
        JewelColor.MOONSTONE -> JewelAccents.moonstone
    }

/** Static drawable id for a jewel (collection screen, objective chips). */
val JewelColor.drawableId: Int
    get() = when (this) {
        JewelColor.RUBY -> R.drawable.jewel_ruby
        JewelColor.SAPPHIRE -> R.drawable.jewel_sapphire
        JewelColor.TOPAZ -> R.drawable.jewel_topaz
        JewelColor.EMERALD -> R.drawable.jewel_emerald
        JewelColor.AMETHYST -> R.drawable.jewel_amethyst
        JewelColor.CYAN_DIAMOND -> R.drawable.jewel_cyan_diamond
        JewelColor.PINK_HEART -> R.drawable.jewel_pink_heart
        JewelColor.MOONSTONE -> R.drawable.jewel_moonstone
    }

val SpecialType.drawableId: Int
    get() = when (this) {
        SpecialType.CARD_BOMB -> R.drawable.special_card_bomb
        SpecialType.CROWN_CLEAR -> R.drawable.special_crown_clear
        SpecialType.JOKER_WILD -> R.drawable.special_joker_wild
        SpecialType.RAINBOW_PRISM -> R.drawable.special_rainbow_prism
    }

/** Dedicated art exists only for the Golden Key; the rest use glyphs in slots. */
val BoosterType.iconDrawableId: Int?
    get() = if (this == BoosterType.GOLDEN_KEY) R.drawable.booster_golden_key else null

/** Emoji glyph fallback for boosters without a dedicated sprite. */
val BoosterType.glyph: String
    get() = when (this) {
        BoosterType.GOLDEN_KEY -> "🗝"
        BoosterType.ROYAL_HAMMER -> "🔨"
        BoosterType.COLOR_FAN -> "🎏"
        BoosterType.EXTRA_MOVES -> "+5"
        BoosterType.SHUFFLE_CARDS -> "🔀"
    }
