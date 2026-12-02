package com.lilyxgame.c.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lilyxgame.c.R
import com.lilyxgame.c.audio.Sfx
import com.lilyxgame.c.audio.SoundManager
import com.lilyxgame.c.ui.components.ImageTextButton
import com.lilyxgame.c.ui.components.PanelBox
import com.lilyxgame.c.ui.components.ParticleOverlay
import com.lilyxgame.c.ui.components.ParticleState
import com.lilyxgame.c.ui.components.RibbonTitle
import com.lilyxgame.c.ui.components.SpriteIcon
import com.lilyxgame.c.ui.theme.Gold
import com.lilyxgame.c.ui.theme.GoldBright
import com.lilyxgame.c.ui.theme.Ember
import com.lilyxgame.c.ui.theme.ScrimVelvet
import com.lilyxgame.c.ui.theme.TextCream
import com.lilyxgame.c.ui.theme.TextRose
import com.lilyxgame.c.ui.theme.TextGlow
import com.lilyxgame.c.ui.theme.withGlow
import org.koin.compose.koinInject
import kotlin.math.cos
import kotlin.math.sin


@Composable
fun GameOverlays(
    state: GameUiState,
    viewModel: GameViewModel,
    onExit: () -> Unit,
    onNextLevel: (Int) -> Unit
) {
    when (state.phase) {
        GamePhase.INTRO -> PreLevelOverlay(state, onStart = { viewModel.beginPlaying() })
        GamePhase.PAUSED -> PauseOverlay(state, viewModel, onExit)
        GamePhase.SHOWTIME -> ShowtimeOverlay()
        GamePhase.VICTORY -> state.summary?.let {
            VictoryOverlay(it, state, onExit = onExit, onReplay = { viewModel.restart() },
                onNext = { if (viewModel.hasNextLevel) onNextLevel(state.level.id + 1) else onExit() },
                hasNext = viewModel.hasNextLevel)
        }

        GamePhase.DEFEAT -> state.summary?.let {
            DefeatOverlay(state, onRetry = { viewModel.restart() }, onExit = onExit)
        }

        else -> Unit
    }


    state.boosterIntro?.let { booster ->
        BoosterIntroDialog(
            booster = booster,
            onConfirm = { viewModel.confirmBoosterIntro() },
            onDismiss = { viewModel.dismissBoosterIntro() }
        )
    }
    if (state.extraMovesOffer) {
        ExtraMovesDialog(
            onAccept = { viewModel.acceptExtraMovesOffer() },
            onDecline = { viewModel.declineExtraMovesOffer() }
        )
    }
}



@Composable
private fun PreLevelOverlay(state: GameUiState, onStart: () -> Unit) {
    Scrim {
        PanelBox(Modifier.fillMaxWidth(0.9f)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "LEVEL ${state.level.id}",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextRose
                )
                Text(
                    state.level.name,
                    style = MaterialTheme.typography.displayMedium.withGlow(TextGlow, 14f),
                    color = GoldBright,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text("OBJECTIVES", style = MaterialTheme.typography.labelMedium, color = TextRose)
                Spacer(Modifier.height(6.dp))
                for (objective in state.level.objectives) {
                    Text(
                        "◆  ${objective.shortLabel}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextCream,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "${state.level.moves} moves",
                    style = MaterialTheme.typography.titleMedium,
                    color = Gold
                )
                Spacer(Modifier.height(14.dp))
                ImageTextButton(
                    text = "START HEIST",
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth(0.75f)
                )
            }
        }
    }
}



@Composable
private fun PauseOverlay(state: GameUiState, viewModel: GameViewModel, onExit: () -> Unit) {
    Scrim {
        PanelBox(Modifier.fillMaxWidth(0.85f)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "PAUSED",
                    style = MaterialTheme.typography.displayMedium.withGlow(TextGlow, 12f),
                    color = GoldBright
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Level ${state.level.id} · ${state.level.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextRose,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                ImageTextButton("RESUME", { viewModel.resume() }, Modifier.fillMaxWidth(0.75f))
                Spacer(Modifier.height(8.dp))
                ImageTextButton(
                    "RESTART", { viewModel.restart() },
                    Modifier.fillMaxWidth(0.62f), primary = false
                )
                Spacer(Modifier.height(6.dp))
                ImageTextButton(
                    "LEAVE VAULT", onExit,
                    Modifier.fillMaxWidth(0.62f), primary = false
                )
            }
        }
    }
}




@Composable
private fun ShowtimeOverlay() {
    val transition = rememberInfiniteTransition(label = "showtime")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "sweep"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(300), RepeatMode.Reverse),
        label = "pulse"
    )
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) { entrance.animateTo(1f, tween(350, easing = EaseOutBack)) }

    Box(Modifier.fillMaxSize().background(Color(0xD2140208))) {

        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.42f)
            for (i in 0 until 4) {
                val angle = sweep * 2f * Math.PI.toFloat() + i * (Math.PI.toFloat() / 2f)
                val dir = Offset(cos(angle), sin(angle))
                drawLine(
                    brush = Brush.linearGradient(
                        listOf(Ember.copy(alpha = 0.35f), Color.Transparent),
                        start = center,
                        end = center + dir * size.height
                    ),
                    start = center,
                    end = center + dir * size.height,
                    strokeWidth = size.width * 0.16f
                )
            }
        }


        val cardCount = 6
        for (i in 0 until cardCount) {
            val t = (sweep + i.toFloat() / cardCount) % 1f
            val angle = t * 2f * Math.PI.toFloat()
            Image(
                painter = painterResource(R.drawable.special_card_bomb),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(52.dp)
                    .graphicsLayer {
                        translationX = cos(angle) * size.width * 2.6f
                        translationY = sin(angle) * size.height * 5.4f
                        rotationZ = t * 360f
                        alpha = 0.85f
                    }
            )
        }

        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.special_joker_wild),
                contentDescription = null,
                modifier = Modifier
                    .size(150.dp)
                    .graphicsLayer {
                        scaleX = pulse * entrance.value
                        scaleY = pulse * entrance.value
                    }
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "SHOWTIME!",
                style = MaterialTheme.typography.displayLarge.withGlow(Ember, 26f),
                fontSize = 44.sp,
                color = GoldBright,
                modifier = Modifier.graphicsLayer {
                    scaleX = entrance.value
                    scaleY = entrance.value
                }
            )
        }
    }
}



@Composable
private fun VictoryOverlay(
    summary: LevelSummary,
    state: GameUiState,
    onExit: () -> Unit,
    onReplay: () -> Unit,
    onNext: () -> Unit,
    hasNext: Boolean
) {
    val sound: SoundManager = koinInject()
    val particles = remember { ParticleState() }
    var starsShown by remember { mutableIntStateOf(0) }

    LaunchedEffect(summary) {
        sound.play(Sfx.VICTORY)
        particles.confetti(80)
        for (i in 1..summary.stars) {
            kotlinx.coroutines.delay(450)
            starsShown = i
            sound.play(Sfx.STAR, pitch = 1f + i * 0.12f)
        }
    }

    Scrim {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RibbonTitle("VICTORY!", Modifier.fillMaxWidth(0.62f))
            PanelBox(Modifier.fillMaxWidth(0.9f)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {


                    Box(
                        Modifier.fillMaxWidth(0.78f).aspectRatio(480f / 120f),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ui_rating_frame),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                        Row(
                            Modifier.fillMaxWidth(0.72f),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (i in 1..3) {
                                val earned = i <= summary.stars
                                val shown = i <= starsShown
                                AnimatedVisibility(
                                    visible = shown || !earned,
                                    enter = scaleIn(tween(300, easing = EaseOutBack)) + fadeIn()
                                ) {
                                    Text(
                                        "★",
                                        fontSize = 30.sp,
                                        color = if (earned && shown) GoldBright else Color(0x38FFE9A8),
                                        style = MaterialTheme.typography.displayMedium.withGlow(
                                            if (earned && shown) Color(0xCC3A1000) else Color.Transparent, 14f
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        "Level ${state.level.id} · ${state.level.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextRose,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        summary.score.toString(),
                        style = MaterialTheme.typography.displayLarge.withGlow(TextGlow, 16f),
                        color = GoldBright
                    )
                    if (summary.isNewBestScore) {
                        Text("NEW BEST!", style = MaterialTheme.typography.labelLarge, color = Ember)
                    }
                    if (summary.movesBonus > 0) {
                        Text(
                            "Moves bonus +${summary.movesBonus}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextCream
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("+${summary.xpGained} XP", style = MaterialTheme.typography.titleMedium, color = Gold)
                    summary.streakLabel?.let {
                        Text(it, style = MaterialTheme.typography.labelLarge, color = Ember)
                    }
                    for (rank in summary.ranksGained) {
                        Text(
                            "⭐ RANK UP — ${rank.title}!",
                            style = MaterialTheme.typography.titleMedium.withGlow(TextGlow, 10f),
                            color = GoldBright,
                            textAlign = TextAlign.Center
                        )
                    }
                    for (achievement in summary.newAchievements) {
                        Text(
                            "🏆 ${achievement.title}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Gold,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (summary.completedChallenges > 0) {
                        Text(
                            "Daily challenge complete! Claim it in the Challenges hall.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextRose,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    ImageTextButton(
                        text = if (hasNext) "NEXT HEIST" else "RETURN TO MAP",
                        onClick = onNext,
                        modifier = Modifier.fillMaxWidth(0.78f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ImageTextButton("REPLAY", onReplay, Modifier.weight(1f), primary = false)
                        ImageTextButton("MAP", onExit, Modifier.weight(1f), primary = false)
                    }
                }
            }
        }
        ParticleOverlay(particles)
    }
}



@Composable
private fun DefeatOverlay(state: GameUiState, onRetry: () -> Unit, onExit: () -> Unit) {
    val sound: SoundManager = koinInject()
    LaunchedEffect(Unit) { sound.play(Sfx.DEFEAT) }
    Scrim {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            RibbonTitle("SO CLOSE...", Modifier.fillMaxWidth(0.62f))
            PanelBox(Modifier.fillMaxWidth(0.88f)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "The vault resisted this time.",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextCream,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    for (status in state.objectives) {
                        Text(
                            "${if (status.done) "✓" else "✗"}  ${status.objective.shortLabel}" +
                                if (status.done) "" else "  (${status.progress}/${status.objective.target})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (status.done) Color(0xFF9BE8B0) else TextRose
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Score ${state.score} · Your rank, collection and boosters are safe. Only the streak multiplier resets.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextRose,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    ImageTextButton("TRY AGAIN", onRetry, Modifier.fillMaxWidth(0.78f))
                    Spacer(Modifier.height(8.dp))
                    ImageTextButton("BACK TO MAP", onExit, Modifier.fillMaxWidth(0.62f), primary = false)
                }
            }
        }
    }
}



@Composable
private fun BoosterIntroDialog(
    booster: com.lilyxgame.c.domain.BoosterType,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Scrim {
        PanelBox(Modifier.fillMaxWidth(0.85f)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    booster.displayName,
                    style = MaterialTheme.typography.displayMedium.withGlow(TextGlow, 12f),
                    color = GoldBright,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    booster.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextCream,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                ImageTextButton("USE IT", onConfirm, Modifier.fillMaxWidth(0.7f))
                Spacer(Modifier.height(8.dp))
                ImageTextButton("NOT NOW", onDismiss, Modifier.fillMaxWidth(0.55f), primary = false)
            }
        }
    }
}

@Composable
private fun ExtraMovesDialog(onAccept: () -> Unit, onDecline: () -> Unit) {
    Scrim {
        PanelBox(Modifier.fillMaxWidth(0.85f)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "OUT OF MOVES!",
                    style = MaterialTheme.typography.displayMedium.withGlow(TextGlow, 12f),
                    color = GoldBright
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Spend one Extra Moves booster for 5 more moves and keep the heist alive?",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextCream,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                ImageTextButton("+5 MOVES", onAccept, Modifier.fillMaxWidth(0.7f))
                Spacer(Modifier.height(8.dp))
                ImageTextButton("GIVE UP", onDecline, Modifier.fillMaxWidth(0.55f), primary = false)
            }
        }
    }
}



@Composable
private fun Scrim(content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier
            .fillMaxSize()
            .background(ScrimVelvet)
            .clickable(interaction, null) {  },
        contentAlignment = Alignment.Center,
        content = content
    )
}
