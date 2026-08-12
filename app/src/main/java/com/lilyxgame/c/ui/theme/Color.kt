package com.lilyxgame.c.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// The masquerade vault palette, sampled from the supplied art.
val VaultNight = Color(0xFF160828)
val VaultDeep = Color(0xFF241040)
val VaultPanel = Color(0xFF2E1550)
val RoyalPurple = Color(0xFF4A1F78)
val NeonMagenta = Color(0xFFE24BD1)
val NeonViolet = Color(0xFFA85BFF)
val Gold = Color(0xFFF3C13A)
val GoldBright = Color(0xFFFFE08A)
val GoldDark = Color(0xFF9C6D14)
val TextCream = Color(0xFFFFF3D6)
val TextLavender = Color(0xFFCBB3E8)
val DangerRed = Color(0xFFE23B4E)
val EmeraldGreen = Color(0xFF3ECF6F)

val GoldGradient = Brush.verticalGradient(listOf(GoldBright, Gold, GoldDark))
val MeterGradient = Brush.horizontalGradient(listOf(NeonMagenta, NeonViolet, GoldBright))

/** Accent color for each jewel, used for glows, trails and particles. */
object JewelAccents {
    val ruby = Color(0xFFFF3B4E)
    val sapphire = Color(0xFF3B7BFF)
    val topaz = Color(0xFFFFC01E)
    val emerald = Color(0xFF9FE8D8)
    val amethyst = Color(0xFFB44BFF)
    val cyan = Color(0xFF3BD9FF)
    val heart = Color(0xFFFF4BA8)
    val moonstone = Color(0xFFE8DFFF)
}
