package com.lilyxgame.c.presentation.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lilyxgame.c.R
import com.lilyxgame.c.domain.DailyGifts
import com.lilyxgame.c.presentation.AppViewModel
import com.lilyxgame.c.ui.components.ImageTextButton
import com.lilyxgame.c.ui.theme.Gold
import com.lilyxgame.c.ui.theme.GoldBright
import com.lilyxgame.c.ui.theme.TextCream
import com.lilyxgame.c.ui.theme.TextLavender
import org.koin.androidx.compose.koinViewModel

private val cardShape = RoundedCornerShape(16.dp)
private val cardColor = Color(0xB2200E3C)

// -------------------------------------------------------------- daily gift

@Composable
fun DailyGiftScreen(onBack: () -> Unit) {
    val viewModel: AppViewModel = koinViewModel()
    val save by viewModel.save.collectAsState()
    val celebration by viewModel.celebration.collectAsState()
    val gift = save.dailyGift
    val canClaim = gift.canClaim(viewModel.today)

    val pulse = rememberInfiniteTransition(label = "giftPulse")
    val giftScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "giftScale"
    )

    Box(Modifier.fillMaxSize()) {
        MetaScreen("DAILY GIFT", onBack) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(6.dp))
                Image(
                    painter = painterResource(R.drawable.reward_daily_gift),
                    contentDescription = "Daily gift",
                    modifier = Modifier
                        .size(140.dp)
                        .graphicsLayer {
                            if (canClaim) {
                                scaleX = giftScale
                                scaleY = giftScale
                            }
                        }
                )
                Text(
                    if (canClaim) "A gift from the Joker awaits!"
                    else "Come back tomorrow for the next gift.",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (canClaim) GoldBright else TextLavender,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Gifts claimed: ${gift.totalClaims} · Missing a day never resets your track.",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextLavender,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
                Spacer(Modifier.height(10.dp))

                // Seven-day track.
                for (day in 0 until DailyGifts.TRACK_LENGTH) {
                    val reward = DailyGifts.rewardFor(day)
                    val isNext = day == gift.streakIndex
                    val passed = day < gift.streakIndex ||
                        (gift.totalClaims > 0 && !canClaim && day == gift.streakIndex - 1)
                    Row(
                        Modifier
                            .fillMaxWidth(0.94f)
                            .padding(vertical = 4.dp)
                            .clip(cardShape)
                            .background(
                                when {
                                    isNext && canClaim -> Color(0xCC57307E)
                                    day < gift.streakIndex -> Color(0x80233318)
                                    else -> cardColor
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (day == DailyGifts.TRACK_LENGTH - 1) "👑" else "🎁",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.width(36.dp)
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Day ${day + 1}" + if (day == DailyGifts.TRACK_LENGTH - 1) " — Grand Gift" else "",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isNext && canClaim) GoldBright else TextCream
                            )
                            Text(
                                reward.describe().joinToString(" · "),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextLavender
                            )
                        }
                        if (day < gift.streakIndex) {
                            Text("✓", style = MaterialTheme.typography.titleLarge, color = Gold)
                        } else if (isNext && canClaim) {
                            Text("TODAY", style = MaterialTheme.typography.labelLarge, color = GoldBright)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                ImageTextButton(
                    text = if (canClaim) "CLAIM TODAY'S GIFT" else "SEE YOU TOMORROW",
                    onClick = { viewModel.claimDailyGift() },
                    modifier = Modifier.fillMaxWidth(0.8f),
                    enabled = canClaim,
                    fontScale = 0.9f
                )
                Spacer(Modifier.height(24.dp))
            }
        }
        CelebrationDialog(celebration) { viewModel.dismissCelebration() }
    }
}

// ------------------------------------------------------------- how to play

@Composable
fun HowToPlayScreen(onBack: () -> Unit) {
    val viewModel: AppViewModel = koinViewModel()
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.markHowToPlaySeen() }

    MetaScreen("HOW TO PLAY", onBack) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HelpSection(
                "🔗", "Connect the jewels",
                "Drag across 3 or more adjacent jewels of the same color — sideways, up, down or " +
                    "diagonally. Slide back to the previous jewel to undo a step. Release to collect the chain."
            )
            HelpSection(
                "🃏", "Forge special pieces",
                "5 in a chain forges a Card Bomb (3×3 blast). 6–7 forges a Royal Crown (clears its row " +
                    "and column). 8+ forges a Joker Wild that links with any color. Close a loop of 6+ " +
                    "jewels to forge a Rainbow Prism that sweeps the most common color!"
            )
            HelpSection(
                "💥", "Fuse combinations",
                "Tap a special piece to detonate it. If another special sits next to it, they fuse into " +
                    "something spectacular — twin bombs, crowned explosions, the Grand Masquerade…"
            )
            HelpSection(
                "🎭", "Joker Showtime",
                "Long chains, cascades, combos and broken obstacles charge the Showtime meter. When it " +
                    "fills, the Joker takes the stage: jewels transform into specials and an automatic " +
                    "chain plays out."
            )
            HelpSection(
                "🧱", "Beat the vault",
                "Cracked tiles break when you clear jewels on them. Chains and padlocks open from " +
                    "adjacent clears. Envelopes unseal beside your chains. Chests must ride gravity to " +
                    "the bottom row. Watch your move counter!"
            )
            HelpSection(
                "🗝", "Boosters",
                "Golden Key opens a lock. Royal Hammer smashes one cell. Color Fan sweeps a color. " +
                    "Extra Moves adds 5 moves. Shuffle Cards redeals the board. Earn charges from gifts, " +
                    "challenges, mastery and ranks — never bought, always earned."
            )
            HelpSection(
                "⭐", "Progress",
                "Score stars, unlock chapters, discover and master every jewel, complete daily " +
                    "challenges and climb the Masquerade Ranks from Masked Guest to Heist Legend."
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun HelpSection(icon: String, title: String, body: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(cardShape)
            .background(cardColor)
            .padding(14.dp)
    ) {
        Text(icon, style = MaterialTheme.typography.titleLarge, modifier = Modifier.width(38.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = GoldBright)
            Spacer(Modifier.height(2.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = TextCream)
        }
    }
}
