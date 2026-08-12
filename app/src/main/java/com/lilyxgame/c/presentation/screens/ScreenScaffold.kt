package com.lilyxgame.c.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lilyxgame.c.R
import com.lilyxgame.c.presentation.RewardCelebration
import com.lilyxgame.c.ui.components.CircleGlyphButton
import com.lilyxgame.c.ui.components.ImageTextButton
import com.lilyxgame.c.ui.components.PanelBox
import com.lilyxgame.c.ui.components.ParticleOverlay
import com.lilyxgame.c.ui.components.ParticleState
import com.lilyxgame.c.ui.components.RibbonTitle
import com.lilyxgame.c.ui.theme.GoldBright
import com.lilyxgame.c.ui.theme.NeonViolet
import com.lilyxgame.c.ui.theme.TextCream
import com.lilyxgame.c.ui.theme.VaultNight
import com.lilyxgame.c.ui.theme.withGlow
import com.lilyxgame.c.audio.Sfx
import com.lilyxgame.c.audio.SoundManager
import org.koin.compose.koinInject

/** Standard chrome for meta screens: vault background, back button, ribbon title. */
@Composable
fun MetaScreen(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundRes: Int = R.drawable.bg_gameplay,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Box(
        modifier
            .fillMaxSize()
            .background(VaultNight)
    ) {
        Image(
            painter = painterResource(backgroundRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleGlyphButton("‹", onBack, Modifier.width(46.dp), fontScale = 1.4f)
                Spacer(Modifier.weight(1f))
                RibbonTitle(title, Modifier.width(210.dp))
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.width(46.dp))
            }
            content()
        }
    }
}

/** Celebration dialog for any claimed [RewardCelebration], with confetti. */
@Composable
fun CelebrationDialog(celebration: RewardCelebration?, onDismiss: () -> Unit) {
    if (celebration == null) return
    val particles = remember { ParticleState() }
    val sound: SoundManager = koinInject()
    LaunchedEffect(celebration) {
        particles.confetti(60)
        sound.play(Sfx.GIFT)
    }
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xB8100422))
            .clickable(interaction, null) {},
        contentAlignment = Alignment.Center
    ) {
        PanelBox(Modifier.fillMaxWidth(0.82f)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    celebration.title,
                    style = MaterialTheme.typography.displayMedium.withGlow(NeonViolet, 14f),
                    color = GoldBright,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Image(
                    painter = painterResource(R.drawable.reward_chest_open),
                    contentDescription = null,
                    modifier = Modifier.size(110.dp)
                )
                Spacer(Modifier.height(6.dp))
                for (line in celebration.reward.describe()) {
                    Text(
                        line,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextCream,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(14.dp))
                ImageTextButton("COLLECT", onDismiss, Modifier.fillMaxWidth(0.66f))
            }
        }
        ParticleOverlay(particles)
    }
}
