package com.lilyxgame.c.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.lilyxgame.c.audio.HapticsManager
import com.lilyxgame.c.audio.Sfx
import com.lilyxgame.c.audio.SoundManager
import com.lilyxgame.c.domain.BoosterType
import com.lilyxgame.c.game.engine.BoardStep
import com.lilyxgame.c.game.engine.ClearFlair
import com.lilyxgame.c.game.engine.ScoreEngine
import com.lilyxgame.c.game.level.Objective
import com.lilyxgame.c.game.engine.ObjectiveStatus
import com.lilyxgame.c.ui.assets.accent
import com.lilyxgame.c.ui.assets.drawableId
import com.lilyxgame.c.ui.assets.glyph
import com.lilyxgame.c.ui.assets.iconDrawableId
import com.lilyxgame.c.ui.assets.rememberGameSprites
import com.lilyxgame.c.ui.components.AnimatedCounter
import com.lilyxgame.c.ui.components.BannerState
import com.lilyxgame.c.ui.components.CircleGlyphButton
import com.lilyxgame.c.ui.components.ComboBannerOverlay
import com.lilyxgame.c.ui.components.FramedProgressBar
import com.lilyxgame.c.ui.components.HudCapsule
import com.lilyxgame.c.ui.components.ParticleOverlay
import com.lilyxgame.c.ui.components.ParticleState
import com.lilyxgame.c.ui.components.ScorePopupOverlay
import com.lilyxgame.c.ui.components.ScorePopupState
import com.lilyxgame.c.ui.components.flairLabel
import com.lilyxgame.c.ui.components.shake
import com.lilyxgame.c.ui.theme.Gold
import com.lilyxgame.c.ui.theme.GoldBright
import com.lilyxgame.c.ui.theme.NeonMagenta
import com.lilyxgame.c.ui.theme.TextCream
import com.lilyxgame.c.ui.theme.TextLavender
import com.lilyxgame.c.ui.theme.VaultNight
import com.lilyxgame.c.ui.theme.withGlow
import com.lilyxgame.c.game.model.SpecialType
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Composable
fun GameScreen(
    levelId: Int,
    onExit: () -> Unit,
    onNextLevel: (Int) -> Unit
) {
    val viewModel: GameViewModel = koinViewModel(key = "game_$levelId") { parametersOf(levelId) }
    val sound: SoundManager = koinInject()
    val haptics: HapticsManager = koinInject()
    val state by viewModel.state.collectAsState()
    val sprites = rememberGameSprites()

    val particles = remember { ParticleState() }
    val popups = remember { ScorePopupState() }
    val banner = remember { BannerState() }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    var movesWarning by remember { mutableIntStateOf(0) }

    val boardCols = state.board.cols.toFloat()
    val boardRows = state.board.rows.toFloat()

    // ------------------------------------------------------------ FX wiring
    LaunchedEffect(viewModel) {
        viewModel.fx.collect { fx ->
            when (fx) {
                is GameFx.SelectTick -> {
                    sound.play(Sfx.SELECT, pitch = 1f + 0.055f * fx.index.coerceAtMost(14))
                    haptics.tick()
                    fx.color?.let { color ->
                        particles.burst(
                            (fx.position.col + 0.5f) / boardCols,
                            (fx.position.row + 0.5f) / boardRows,
                            color.accent, count = 3, speed = 0.2f
                        )
                    }
                }

                is GameFx.Deselect -> sound.play(Sfx.SELECT, volume = 0.5f, pitch = 0.8f)

                GameFx.InvalidLink -> sound.play(Sfx.INVALID, volume = 0.6f)

                GameFx.LoopClosed -> {
                    sound.play(Sfx.SPECIAL_CREATE)
                    haptics.medium()
                }

                is GameFx.ChainReleased -> {
                    sound.play(Sfx.CHAIN, pitch = 1f + (fx.size - 3) * 0.04f)
                    haptics.light()
                }

                GameFx.ShowtimeBegin -> {
                    sound.play(Sfx.SHOWTIME)
                    haptics.heavy()
                    shakeTrigger++
                }

                GameFx.OutOfMovesWarning -> movesWarning++

                GameFx.BoosterUsed -> {
                    sound.play(Sfx.CLICK)
                    haptics.light()
                }

                is GameFx.Step -> handleStep(fx.step, boardCols, boardRows, particles, popups, banner, sound, haptics) {
                    shakeTrigger++
                }
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(VaultNight)
    ) {
        Image(
            painter = painterResource(R.drawable.bg_gameplay),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp)
                .shake(shakeTrigger, magnitude = 14f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameHud(state, movesWarning, onPause = { viewModel.pause() })
            ObjectiveRow(state.objectives)
            Spacer(Modifier.height(4.dp))

            Box(Modifier.fillMaxWidth()) {
                BoardView(
                    state = state,
                    sprites = sprites,
                    onDragStart = viewModel::onDragStart,
                    onDragOver = viewModel::onDragOver,
                    onDragEnd = viewModel::onDragEnd,
                    onTap = viewModel::onCellTap
                )
                // Popups & particles live in board-space.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(boardCols / boardRows)
                ) {
                    ParticleOverlay(particles)
                    ScorePopupOverlay(popups)
                }
            }

            Spacer(Modifier.height(10.dp))
            ShowtimeMeter(state.meter)
            Spacer(Modifier.weight(1f))
            BoosterRow(
                counts = state.boosterCounts,
                armed = state.armedBooster,
                onTap = viewModel::onBoosterSlotTap
            )
            Spacer(Modifier.height(8.dp))
        }

        ComboBannerOverlay(banner)

        // Booster hint bar.
        AnimatedVisibility(
            visible = state.boosterNotice != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 130.dp)
        ) {
            val interaction = remember { MutableInteractionSource() }
            Text(
                text = state.boosterNotice.orEmpty(),
                style = MaterialTheme.typography.labelLarge.withGlow(VaultNight, 8f),
                color = GoldBright,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xD0221040))
                    .clickable(interaction, null) { viewModel.dismissBoosterNotice() }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        GameOverlays(
            state = state,
            viewModel = viewModel,
            onExit = onExit,
            onNextLevel = onNextLevel
        )
    }
}

// -------------------------------------------------------------------- steps

private fun handleStep(
    step: BoardStep,
    cols: Float,
    rows: Float,
    particles: ParticleState,
    popups: ScorePopupState,
    banner: BannerState,
    sound: SoundManager,
    haptics: HapticsManager,
    onShake: () -> Unit
) {
    fun fx(col: Int, row: Int) = (col + 0.5f) / cols to (row + 0.5f) / rows

    when (step) {
        is BoardStep.Clear -> {
            val big = step.flair >= ClearFlair.AMAZING
            if (step.cascadeDepth > 0) sound.play(Sfx.CASCADE, pitch = 1f + step.cascadeDepth * 0.1f)
            else if (step.epicenters.isNotEmpty()) sound.play(Sfx.SPECIAL_BLAST)
            for ((pos, score) in step.scoreAt) {
                val (x, y) = fx(pos.col, pos.row)
                if (score >= 50 || step.positions.size <= 8) {
                    popups.add("+$score", x, y)
                }
            }
            val burstTargets = step.positions.take(14)
            for (pos in burstTargets) {
                val (x, y) = fx(pos.col, pos.row)
                particles.burst(x, y, if (big) NeonMagenta else GoldBright, count = if (big) 8 else 5)
            }
            val label = step.comboLabel ?: flairLabel(step.flair)
            if (label != null) {
                banner.show(label)
                if (step.comboLabel != null) sound.play(Sfx.COMBO)
            }
            if (big || step.epicenters.isNotEmpty()) {
                haptics.medium()
                onShake()
            }
        }

        is BoardStep.SpecialSpawn -> {
            sound.play(Sfx.SPECIAL_CREATE)
            haptics.light()
            val (x, y) = fx(step.position.col, step.position.row)
            particles.burst(x, y, GoldBright, count = 12, speed = 0.4f)
        }

        is BoardStep.ObstacleHit -> {
            if (step.broken.isNotEmpty() || step.brokenTiles.isNotEmpty()) {
                sound.play(Sfx.OBSTACLE)
                haptics.light()
                for (pos in step.broken + step.brokenTiles) {
                    val (x, y) = fx(pos.col, pos.row)
                    particles.burst(x, y, Gold, count = 7, speed = 0.3f)
                }
            }
        }

        is BoardStep.EnvelopeOpened -> {
            sound.play(Sfx.ENVELOPE)
            for (pos in step.positions) {
                val (x, y) = fx(pos.col, pos.row)
                popups.add("+${ScoreEngine.ENVELOPE_SCORE}", x, y, color = TextCream)
                particles.burst(x, y, TextCream, count = 9)
            }
        }

        is BoardStep.ChestDelivered -> {
            sound.play(Sfx.CHEST)
            haptics.medium()
            for (pos in step.positions) {
                val (x, y) = fx(pos.col, pos.row)
                popups.add("+${ScoreEngine.CHEST_SCORE}", x, y, big = true)
                particles.burst(x, y, GoldBright, count = 16, speed = 0.5f)
            }
        }

        is BoardStep.Gravity -> Unit

        is BoardStep.Shuffle -> {
            sound.play(Sfx.SHUFFLE)
            if (step.reason == BoardStep.ShuffleReason.NO_MOVES) banner.show("RESHUFFLED!")
        }
    }
}

// --------------------------------------------------------------------- HUD

@Composable
private fun GameHud(state: GameUiState, movesWarning: Int, onPause: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircleGlyphButton(
            glyph = "⏸",
            onClick = onPause,
            modifier = Modifier.width(44.dp)
        )
        Spacer(Modifier.width(8.dp))
        HudCapsule(Modifier.weight(1.25f).aspectRatio(468f / 185f)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("SCORE", style = MaterialTheme.typography.labelSmall, color = TextLavender)
                AnimatedCounter(
                    state.score,
                    style = MaterialTheme.typography.titleMedium.withGlow(VaultNight, 6f),
                    color = GoldBright
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        HudCapsule(
            Modifier
                .weight(0.9f)
                .aspectRatio(468f / 185f)
                .shake(movesWarning, magnitude = 5f)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("MOVES", style = MaterialTheme.typography.labelSmall, color = TextLavender)
                Text(
                    text = state.movesLeft.toString(),
                    style = MaterialTheme.typography.titleMedium.withGlow(VaultNight, 6f),
                    color = if (state.movesLeft <= 5) Color(0xFFFF7B6B) else TextCream
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        HudCapsule(Modifier.weight(0.8f).aspectRatio(468f / 185f)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("LEVEL", style = MaterialTheme.typography.labelSmall, color = TextLavender)
                Text(
                    text = state.level.id.toString(),
                    style = MaterialTheme.typography.titleMedium.withGlow(VaultNight, 6f),
                    color = TextCream
                )
            }
        }
    }
}

@Composable
private fun ObjectiveRow(objectives: List<ObjectiveStatus>) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.Center
    ) {
        for (status in objectives) {
            ObjectiveChip(status)
            Spacer(Modifier.width(10.dp))
        }
    }
}

@Composable
private fun ObjectiveChip(status: ObjectiveStatus) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (status.done) Color(0x8827A045) else Color(0x88221040))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        val iconId = when (val objective = status.objective) {
            is Objective.CollectJewels -> objective.color.drawableId
            is Objective.ClearTiles -> R.drawable.obstacle_cracked_tile
            is Objective.BreakChains -> R.drawable.obstacle_chain
            is Objective.OpenLocks -> R.drawable.obstacle_padlock
            is Objective.OpenEnvelopes -> R.drawable.obstacle_card_envelope
            is Objective.DeliverChests -> R.drawable.reward_chest_closed
            is Objective.CreateSpecials -> (objective.type ?: SpecialType.CARD_BOMB).drawableId
            is Objective.ActivateShowtime -> R.drawable.special_joker_wild
            is Objective.ReachScore -> null
        }
        if (iconId != null) {
            Image(
                painter = painterResource(iconId),
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Text("★", color = Gold, style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = if (status.done) "✓" else "${status.progress}/${status.objective.target}",
            style = MaterialTheme.typography.labelMedium,
            color = if (status.done) Color(0xFFB9FFC8) else TextCream
        )
    }
}

@Composable
private fun ShowtimeMeter(meter: Int) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.special_joker_wild),
            contentDescription = null,
            modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = if (meter >= ScoreEngine.METER_MAX) "SHOWTIME READY!" else "JOKER SHOWTIME",
                style = MaterialTheme.typography.labelSmall,
                color = if (meter >= ScoreEngine.METER_MAX) NeonMagenta else TextLavender
            )
            FramedProgressBar(
                fraction = meter.toFloat() / ScoreEngine.METER_MAX,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun BoosterRow(
    counts: Map<BoosterType, Int>,
    armed: BoosterType?,
    onTap: (BoosterType) -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        for (type in BoosterType.entries) {
            BoosterSlot(
                type = type,
                count = counts[type] ?: 0,
                armed = armed == type,
                onTap = { onTap(type) }
            )
        }
    }
}

@Composable
private fun BoosterSlot(type: BoosterType, count: Int, armed: Boolean, onTap: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val scale by animateFloatAsState(if (armed) 1.12f else 1f, label = "boosterScale")
    Box(
        Modifier
            .size(56.dp)
            .clickable(interaction, null, onClick = onTap),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ui_booster_slot),
            contentDescription = type.displayName,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayerScale(scale),
            contentScale = ContentScale.Fit,
            alpha = if (count > 0) 1f else 0.4f
        )
        val icon = type.iconDrawableId
        if (icon != null) {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(34.dp).graphicsLayerScale(scale),
                alpha = if (count > 0) 1f else 0.4f
            )
        } else {
            Text(
                type.glyph,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.graphicsLayerScale(scale)
            )
        }
        // Count badge.
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .size(20.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (count > 0) Gold else Color(0xFF5A4470)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = VaultNight
            )
        }
        if (armed) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x33FFE08A))
            )
        }
    }
}

private fun Modifier.graphicsLayerScale(scale: Float): Modifier =
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
