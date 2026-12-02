package com.lilyxgame.c.presentation.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lilyxgame.c.R
import com.lilyxgame.c.domain.MasqueradeRanks
import com.lilyxgame.c.presentation.AppViewModel
import com.lilyxgame.c.ui.components.CircleGlyphButton
import com.lilyxgame.c.ui.components.FramedProgressBar
import com.lilyxgame.c.ui.components.ImageTextButton
import com.lilyxgame.c.ui.theme.CardVelvet
import com.lilyxgame.c.ui.theme.Ember
import com.lilyxgame.c.ui.theme.GoldBright
import com.lilyxgame.c.ui.theme.TextGlow
import com.lilyxgame.c.ui.theme.TextRose
import com.lilyxgame.c.ui.theme.VelvetNight
import com.lilyxgame.c.ui.theme.withGlow
import org.koin.androidx.compose.koinViewModel

@Composable
fun MainMenuScreen(
    onPlay: () -> Unit,
    onCollection: () -> Unit,
    onAchievements: () -> Unit,
    onChallenges: () -> Unit,
    onProfile: () -> Unit,
    onRecords: () -> Unit,
    onHowToPlay: () -> Unit,
    onSettings: () -> Unit,
    onGift: () -> Unit
) {
    val viewModel: AppViewModel = koinViewModel()
    val save by viewModel.save.collectAsState()
    val celebration by viewModel.celebration.collectAsState()
    val rank = MasqueradeRanks.rankFor(save.xp)
    val giftReady = save.dailyGift.canClaim(viewModel.today)
    val challengesReady = save.dailyChallenges.challenges.any { it.done && !it.claimed }

    val pulse = rememberInfiniteTransition(label = "menuPulse")
    val giftPulse by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "giftPulse"
    )

    Box(Modifier.fillMaxSize().background(VelvetNight)) {
        Image(
            painter = painterResource(R.drawable.bg_main_menu),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(6.dp))


            val interaction = remember { MutableInteractionSource() }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardVelvet)
                    .clickable(interaction, null, onClick = onProfile)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🎭", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        rank.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldBright
                    )
                    FramedProgressBar(
                        fraction = MasqueradeRanks.progressToNext(save.xp),
                        modifier = Modifier.fillMaxWidth(0.85f)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("★ ${save.progress.totalStars}", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                    Text("${save.xp} XP", style = MaterialTheme.typography.labelSmall, color = TextRose)
                }
            }

            Spacer(Modifier.height(4.dp))
            Image(
                painter = painterResource(R.drawable.logo_classic_jewels),
                contentDescription = "Classic Jewels: Masquerade Heist",
                modifier = Modifier.fillMaxWidth(0.92f)
            )

            Spacer(Modifier.weight(1f))

            ImageTextButton(
                text = "PLAY",
                onClick = onPlay,
                modifier = Modifier.fillMaxWidth(0.66f),
                fontScale = 1.15f
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(0.9f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ImageTextButton("COLLECTION", onCollection, Modifier.weight(1f), primary = false)
                ImageTextButton("CHALLENGES", onChallenges, Modifier.weight(1f), primary = false)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(0.9f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ImageTextButton("ACHIEVEMENTS", onAchievements, Modifier.weight(1f), primary = false)
                ImageTextButton("RECORDS", onRecords, Modifier.weight(1f), primary = false)
            }
            Spacer(Modifier.height(14.dp))


            Row(
                Modifier.fillMaxWidth(0.94f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleGlyphButton("⚙", onSettings, Modifier.width(46.dp), fontScale = 0.9f)
                CircleGlyphButton("?", onHowToPlay, Modifier.width(46.dp), fontScale = 0.9f)
                CircleGlyphButton("🎭", onProfile, Modifier.width(46.dp), fontScale = 0.9f)


                Box {
                    val giftInteraction = remember { MutableInteractionSource() }
                    Image(
                        painter = painterResource(R.drawable.reward_daily_gift),
                        contentDescription = "Daily Gift",
                        modifier = Modifier
                            .size(54.dp)
                            .graphicsLayer {
                                if (giftReady) {
                                    scaleX = giftPulse
                                    scaleY = giftPulse
                                }
                            }
                            .clickable(giftInteraction, null, onClick = onGift)
                    )
                    if (giftReady || challengesReady) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .size(18.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Ember),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("!", style = MaterialTheme.typography.labelSmall, color = VelvetNight)
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "A fictional puzzle adventure · no purchases, ever",
                style = MaterialTheme.typography.labelSmall.withGlow(TextGlow, 6f),
                color = TextRose,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
        }

        CelebrationDialog(celebration) { viewModel.dismissCelebration() }
    }
}
